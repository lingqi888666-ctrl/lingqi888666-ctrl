package com.example.ecommerce.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
    packages = "com.example.ecommerce",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
  @ArchTest
  static final ArchRule domainIsIndependent =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..application..",
              "..presentation..",
              "..infrastructure..",
              "org.springframework..",
              "jakarta..");

  @ArchTest
  static final ArchRule applicationPointsInwards =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..infrastructure..", "..presentation..", "org.springframework..", "jakarta..");

  @ArchTest
  static final ArchRule controllersDoNotAccessInfrastructure =
      noClasses()
          .that()
          .resideInAPackage("..presentation..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..infrastructure..");

  @ArchTest
  static final ArchRule infrastructureDoesNotDependOnHttp =
      noClasses()
          .that()
          .resideInAPackage("..infrastructure..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..presentation..");

  @ArchTest
  static final ArchRule repositoryImplementationsImplementPorts =
      classes()
          .that()
          .resideInAPackage("..infrastructure.persistence..")
          .and()
          .haveSimpleNameEndingWith("Repository")
          .should()
          .implement(
              com.tngtech.archunit.base.DescribedPredicate.describe(
                  "application repository interface",
                  c -> c.getPackageName().equals("com.example.ecommerce.application.port.out")));
}
