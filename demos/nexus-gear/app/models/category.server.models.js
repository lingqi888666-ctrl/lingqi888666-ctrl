'use strict';
const db = require('../lib/database');
const list = done => db.each('SELECT category_id, name FROM categories ORDER BY category_id', [], done);
const forItem = (id, done) => db.each(`SELECT c.category_id, c.name FROM categories c
    JOIN item_categories ic ON ic.category_id = c.category_id WHERE ic.item_id = ? ORDER BY c.category_id`, [id], done);
module.exports = { list, forItem };
