'use strict';

const db = require('../lib/database');
const list = (itemId, done) => db.each('SELECT question_id, question AS question_text, answer AS answer_text FROM questions WHERE item_id = ? ORDER BY question_id DESC', [itemId], done);
const create = (itemId, userId, question, done) => db.run('INSERT INTO questions (question, asked_by, item_id) VALUES (?,?,?)', [question, userId, itemId], done);
const find = (questionId, done) => db.get('SELECT q.question_id, i.creator_id FROM questions q JOIN items i ON i.item_id = q.item_id WHERE q.question_id = ?', [questionId], done);
const answer = (questionId, text, done) => db.run('UPDATE questions SET answer = ? WHERE question_id = ?', [text, questionId], done);

module.exports = { list, create, find, answer };
