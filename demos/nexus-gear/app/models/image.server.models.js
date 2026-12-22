'use strict';
const db = require('../lib/database');
const { randomUUID } = require('node:crypto');
const { HttpError } = require('../lib/http');
function create(userId, mime, content, done) {
    const id = randomUUID();
    db.transaction((connection, finish) => {
        connection.run('DELETE FROM item_images WHERE uploaded_by = ? AND item_id IS NULL AND created_at < ?', [userId, Date.now() - 86400000], error => {
            if (error) return finish(error);
            connection.get('SELECT COUNT(*) AS count FROM item_images WHERE uploaded_by = ? AND item_id IS NULL', [userId], (error, row) => {
                if (error) return finish(error);
                if (row.count >= 20) return finish(new HttpError(400, 'Too many pending images. Use an existing upload or try again tomorrow.'));
                connection.run('INSERT INTO item_images (image_id, uploaded_by, mime, content, created_at) VALUES (?,?,?,?,?)',
                    [id, userId, mime, content, Date.now()], error => finish(error, { image_id: id }));
            });
        });
    }, done);
}
const forItem = (id, done) => db.get('SELECT mime, content FROM item_images WHERE item_id = ?', [id], done);
const hasImage = (id, done) => db.get('SELECT image_id FROM item_images WHERE item_id = ?', [id], done);
module.exports = { create, forItem, hasImage };
