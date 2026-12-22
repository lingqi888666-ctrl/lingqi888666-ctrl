'use strict';

const Joi = require('joi');
const { fail } = require('./http');
const text = () => Joi.string().pattern(/\S/).required();
const integer = () => Joi.number().integer().min(0).max(Number.MAX_SAFE_INTEGER);
const email = () => Joi.string().email({ tlds: { allow: false } }).required();
const strongPassword = Joi.string().min(8).max(30)
    .pattern(/[a-z]/).pattern(/[A-Z]/).pattern(/[0-9]/).pattern(/[^a-zA-Z0-9\s]/).required();
const numericParameter = (minimum, maximum) => Joi.string().pattern(/^\d+$/).custom((value, helpers) => {
    const number = Number(value);
    return Number.isSafeInteger(number) && number >= minimum && number <= maximum
        ? number : helpers.error('any.invalid');
});
const pathId = Joi.string().pattern(/^[1-9]\d*$/).custom((value, helpers) =>
    Number.isSafeInteger(Number(value)) ? Number(value) : helpers.error('any.invalid')).required();
const searchQuery = Joi.object({
    q: Joi.string().allow(''),
    status: Joi.string().valid('BID', 'OPEN', 'ARCHIVE'),
    category_id: numericParameter(1, Number.MAX_SAFE_INTEGER),
    limit: numericParameter(1, 100).default(20),
    offset: numericParameter(0, Number.MAX_SAFE_INTEGER).default(0)
}).required();

const schemas = {
    user: Joi.object({ first_name: text(), last_name: text(), email: email(), password: strongPassword }).required(),
    login: Joi.object({ email: email(), password: text() }).required(),
    item: Joi.object({
        name: text(), description: text(), starting_bid: integer().required(),
        category_ids: Joi.array().items(Joi.number().integer().min(1).max(Number.MAX_SAFE_INTEGER)).unique().max(13),
        image_id: Joi.string().guid({ version: 'uuidv4' }),
        // The official valid fixtures include millisecond timestamps as strings.
        end_date: Joi.alternatives().try(integer(), Joi.string().pattern(/^\d+$/)).required()
    }).required(),
    bid: Joi.object({ amount: integer().required() }).required(),
    question: Joi.object({ question_text: text() }).required(),
    answer: Joi.object({ answer_text: text() }).required()
};

function body(name, payload) {
    const { error, value } = schemas[name].validate(payload, { convert: false, allowUnknown: false });
    if (error) fail(400, error.details[0].message);
    if (name === 'item') {
        value.end_date = Number(value.end_date);
        if (!Number.isSafeInteger(value.end_date) || value.end_date <= Date.now()) {
            fail(400, 'end_date must be a future timestamp in milliseconds.');
        }
    }
    return value;
}

function id(value) {
    const result = pathId.validate(value, { convert: false });
    if (result.error) fail(404, 'Resource not found.');
    return result.value;
}

function query(params) {
    const { error, value } = searchQuery.validate(params, { convert: false, allowUnknown: false });
    if (error) fail(400, error.details[0].message);
    return value;
}

module.exports = { body, id, query };
