package com.example.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ecommerce.application.port.out.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {
  @Test
  void duplicateFieldsAndNumericPaymentValuesAreRejected() throws Exception {
    postJson("/api/v1/baskets", "{\"customerId\":1234,\"customerId\":9999}")
        .andExpect(status().isBadRequest());
    String id = filled();
    postJson(
            "/api/v1/orders",
            payment(id, "4000056655665556", "01/27", "")
                .replace("\"4000056655665556\"", "4000056655665556"))
        .andExpect(status().isBadRequest());
  }

  @TestConfiguration
  static class FixedTime {
    @Bean
    @Primary
    Clock testClock() {
      return Clock.fixed(Instant.parse("2026-11-20T00:00:00Z"), ZoneOffset.UTC);
    }
  }

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;
  @Autowired OrderRepository orders;

  private ResultActions postJson(String path, String body) throws Exception {
    return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
  }

  private String basket() throws Exception {
    String body =
        postJson("/api/v1/baskets", "{\"customerId\":1234}")
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return json.readTree(body).get("basketId").asText();
  }

  private String filled() throws Exception {
    String id = basket();
    postJson("/api/v1/baskets/" + id + "/items", "{\"productCode\":\"P1001\",\"quantity\":2}")
        .andExpect(status().isOk());
    postJson("/api/v1/baskets/" + id + "/items", "{\"productCode\":\"P1002\",\"quantity\":1}")
        .andExpect(status().isOk());
    return id;
  }

  private String payment(String id, String number, String expiry, String extra) {
    return "{\"basketId\":\""
        + id
        + "\",\"payment\":{\"cardNumber\":\""
        + number
        + "\",\"expiry\":\""
        + expiry
        + "\"}"
        + extra
        + "}";
  }

  @Test
  void completeHappyPathSavesAndRetrievesOrder() throws Exception {
    mvc.perform(get("/api/v1/products"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(5));
    String id = filled();
    mvc.perform(
            put("/api/v1/baskets/" + id + "/promotion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"discountCode\":\"DISCOUNT10\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalPrice").value(162.00));
    String body =
        postJson("/api/v1/orders", payment(id, "4000056655665556", "01/27", ""))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.totalPrice").value(162.00))
            .andExpect(jsonPath("$.subtotal").value(180.00))
            .andExpect(jsonPath("$.discountAmount").value(18.00))
            .andExpect(jsonPath("$.status").value("PAID"))
            .andExpect(header().exists("Location"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertThat(body).doesNotContain("4000056655665556", "cardNumber", "expiry");
    String orderId = json.readTree(body).get("orderId").asText();
    mvc.perform(get("/api/v1/orders/" + orderId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.basketId").value(id));
    mvc.perform(get("/api/v1/orders"))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString(orderId)));
    mvc.perform(get("/api/v1/baskets/" + id)).andExpect(jsonPath("$.status").value("CHECKED_OUT"));
    postJson("/api/v1/orders", payment(id, "4000056655665556", "01/27", ""))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("BASKET_ALREADY_CHECKED_OUT"));
    postJson("/api/v1/baskets/" + id + "/items", "{\"productCode\":\"P1001\",\"quantity\":1}")
        .andExpect(status().isConflict());
    mvc.perform(
            put("/api/v1/baskets/" + id + "/promotion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"discountCode\":\"DISCOUNT20\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void checkoutOverrideDiscount20() throws Exception {
    String id = filled();
    postJson(
            "/api/v1/orders",
            payment(id, "4000056655665556", "11/26", ",\"discountCode\":\"DISCOUNT20\""))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.totalPrice").value(144.00));
  }

  @Test
  void checkoutWithoutDiscount() throws Exception {
    String id = filled();
    postJson("/api/v1/orders", payment(id, "4000056655665556", "01/27", ""))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.totalPrice").value(180.00));
  }

  @Test
  void invalidLuhnDoesNotSaveOrApplyOverrideAndCanRetry() throws Exception {
    String id = filled();
    int before = orders.findAll().size();
    String error =
        postJson(
                "/api/v1/orders",
                payment(id, "4000056655665557", "01/27", ",\"discountCode\":\"DISCOUNT20\""))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errorCode").value("INVALID_CARD_NUMBER"))
            .andExpect(jsonPath("$.requestId").isNotEmpty())
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertThat(error).doesNotContain("4000056655665557");
    assertThat(orders.findAll()).hasSize(before);
    mvc.perform(get("/api/v1/baskets/" + id))
        .andExpect(jsonPath("$.status").value("ACTIVE"))
        .andExpect(jsonPath("$.promotionCode").isEmpty())
        .andExpect(jsonPath("$.totalPrice").value(180.00));
    postJson("/api/v1/orders", payment(id, "4000056655665556", "01/27", ""))
        .andExpect(status().isCreated());
  }

  @Test
  void expiredCardDoesNotSave() throws Exception {
    String id = filled();
    int before = orders.findAll().size();
    postJson("/api/v1/orders", payment(id, "4000056655665556", "10/26", ""))
        .andExpect(status().isUnprocessableEntity())
        .andExpect(jsonPath("$.errorCode").value("EXPIRED_CARD"));
    assertThat(orders.findAll()).hasSize(before);
  }

  @ParameterizedTest
  @ValueSource(strings = {"13/27", "00/27", "1/27", "garbage"})
  void invalidExpiryFormat(String expiry) throws Exception {
    postJson("/api/v1/orders", payment(filled(), "4000056655665556", expiry, ""))
        .andExpect(status().isBadRequest());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{}",
        "{\"customerId\":null}",
        "{\"customerId\":0}",
        "{\"customerId\":-1}",
        "{\"customerId\":\"1234\"}",
        "{\"customerId\":1234.5}",
        "{\"customerId\":1234,\"unknown\":1}",
        "{"
      })
  void invalidCreatePayloads(String body) throws Exception {
    postJson("/api/v1/baskets", body)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.timestamp").isNotEmpty())
        .andExpect(jsonPath("$.path").value("/api/v1/baskets"));
  }

  @Test
  void unknownCustomer() throws Exception {
    postJson("/api/v1/baskets", "{\"customerId\":9999}").andExpect(status().isNotFound());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{}",
        "{\"productCode\":\"P1001\",\"quantity\":0}",
        "{\"productCode\":\"P1001\",\"quantity\":-1}",
        "{\"productCode\":\"P1001\",\"quantity\":1.2}",
        "{\"productCode\":\"P1001\",\"quantity\":\"2\"}",
        "{\"productCode\":\"P1001\",\"quantity\":2147483648}",
        "{\"productCode\":\" \",\"quantity\":1}"
      })
  void invalidItemPayloads(String body) throws Exception {
    postJson("/api/v1/baskets/" + basket() + "/items", body).andExpect(status().isBadRequest());
  }

  @Test
  void invalidProduct() throws Exception {
    postJson(
            "/api/v1/baskets/" + basket() + "/items",
            "{\"productCode\":\"UNKNOWN\",\"quantity\":1}")
        .andExpect(status().isNotFound());
  }

  @Test
  void invalidPromotion() throws Exception {
    mvc.perform(
            put("/api/v1/baskets/" + basket() + "/promotion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"discountCode\":\"INVALID30\"}"))
        .andExpect(status().isUnprocessableEntity());
  }

  @Test
  void emptyBasket() throws Exception {
    postJson("/api/v1/orders", payment(basket(), "4000056655665556", "01/27", ""))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("EMPTY_BASKET"));
  }

  @Test
  void badAndMissingResourceIds() throws Exception {
    mvc.perform(get("/api/v1/baskets/not-a-uuid")).andExpect(status().isBadRequest());
    mvc.perform(get("/api/v1/baskets/" + UUID.randomUUID())).andExpect(status().isNotFound());
    mvc.perform(get("/api/v1/orders/" + UUID.randomUUID())).andExpect(status().isNotFound());
    postJson(
            "/api/v1/orders",
            payment(UUID.randomUUID().toString(), "4000056655665556", "01/27", ""))
        .andExpect(status().isNotFound());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{}",
        "{\"basketId\":\"bad\"}",
        "{\"payment\":{}}",
        "{\"basketId\":null,\"payment\":null}"
      })
  void invalidCheckoutPayloads(String body) throws Exception {
    postJson("/api/v1/orders", body).andExpect(status().isBadRequest());
  }

  @Test
  void httpErrorsAreUniform() throws Exception {
    mvc.perform(get("/api/v1/unknown"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
    mvc.perform(delete("/api/v1/products"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.status").value(405));
    mvc.perform(post("/api/v1/baskets").contentType(MediaType.TEXT_PLAIN).content("x"))
        .andExpect(status().isUnsupportedMediaType());
  }
}
