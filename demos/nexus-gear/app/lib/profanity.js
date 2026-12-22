'use strict';

const Filter = require('bad-words');
const { fail } = require('./http');
const filter = new Filter();

function checkContent(payload, fields) {
    for (const field of fields) {
        // Normalize the checked copy; preserve the user's accepted text in storage.
        const text = payload[field].normalize('NFKC').replace(/[\u200B-\u200D\uFEFF]/g, '');
        if (filter.isProfane(text)) fail(400, `Please remove offensive language from ${field}.`);
    }
    return payload;
}

module.exports = { checkContent };
