'use strict';

const db = require('../lib/database');
const { HttpError } = require('../lib/http');
const listColumns = 'i.item_id, i.name, i.description, i.end_date, i.creator_id, u.first_name, u.last_name';
const joinedItems = ' FROM items i JOIN users u ON u.user_id = i.creator_id';

const find = (itemId, done) => db.get('SELECT i.*, u.first_name, u.last_name' + joinedItems + ' WHERE i.item_id = ?', [itemId], done);
function create(item, creatorId, done) {
    const sql = 'INSERT INTO items (name, description, starting_bid, start_date, end_date, creator_id) VALUES (?,?,?,?,?,?)';
    const params = [item.name, item.description, item.starting_bid, Date.now(), item.end_date, creatorId];
    const ids = item.category_ids || [];
    if (!ids.length && !item.image_id) return db.run(sql, params, done);
    db.transaction((connection, finish) => {
        const imageId = item.image_id;
        function insert() {
            connection.run(sql, params, (error, created) => {
                if (error) return finish(error);
                let index = 0;
                function link(error) {
                    if (error) return finish(error);
                    if (index === ids.length) {
                        if (!imageId) return finish(null, created);
                        return connection.run('UPDATE item_images SET item_id = ? WHERE image_id = ?', [created.id, imageId], error => finish(error, created));
                    }
                    connection.run('INSERT INTO item_categories (item_id, category_id) VALUES (?, ?)', [created.id, ids[index++]], link);
                }
                link();
            });
        }
        function validateImage() {
            if (!imageId) return insert();
            connection.get('SELECT image_id FROM item_images WHERE image_id = ? AND uploaded_by = ? AND item_id IS NULL', [imageId, creatorId], (error, image) => {
                if (error) return finish(error);
                if (!image) return finish(new HttpError(400, 'The selected image is unavailable. Upload your product photo again.'));
                insert();
            });
        }
        if (!ids.length) return validateImage();
        connection.get('SELECT COUNT(*) AS count FROM categories WHERE category_id IN (' + ids.map(() => '?').join(',') + ')', ids, (error, row) => {
            if (error) return finish(error);
            if (row.count !== ids.length) return finish(new HttpError(400, 'Choose existing categories.'));
            validateImage();
        });
    }, done);
}
const highestBid = (itemId, done) => db.get(
    'SELECT b.amount, u.user_id, u.first_name, u.last_name FROM bids b JOIN users u ON u.user_id = b.user_id WHERE b.item_id = ? ORDER BY b.amount DESC, b.timestamp DESC LIMIT 1', [itemId], done);
const bidHistory = (itemId, done) => db.each(
    'SELECT b.item_id, b.amount, b.timestamp, b.user_id, u.first_name, u.last_name FROM bids b JOIN users u ON u.user_id = b.user_id WHERE b.item_id = ? ORDER BY b.timestamp DESC, b.amount DESC', [itemId], done);

function bid(itemId, userId, amount, done) {
    const now = Date.now();
    // One conditional INSERT validates the latest bid inside the database write.
    db.run(`INSERT INTO bids (item_id, user_id, amount, timestamp)
        SELECT i.item_id, ?, ?, ? FROM items i
        WHERE i.item_id = ? AND i.creator_id != ? AND i.start_date <= ? AND i.end_date > ?
        AND ? > COALESCE((SELECT MAX(amount) FROM bids WHERE item_id = i.item_id), i.starting_bid)`,
        [userId, amount, now, itemId, userId, now, now, amount], done);
}

function search(filters, userId, done) {
    const clauses = [], params = [];
    if (filters.category_id !== undefined) {
        clauses.push('EXISTS (SELECT 1 FROM item_categories ic WHERE ic.item_id = i.item_id AND ic.category_id = ?)');
        params.push(filters.category_id);
    }
    if (filters.q !== undefined) {
        const literal = filters.q.replace(/[\\%_]/g, char => '\\' + char);
        clauses.push("i.name LIKE ? ESCAPE '\\'");
        params.push('%' + literal + '%');
    }
    if (filters.status === 'BID') {
        clauses.push('EXISTS (SELECT 1 FROM bids b WHERE b.item_id = i.item_id AND b.user_id = ?)');
        params.push(userId);
    } else if (filters.status === 'OPEN' || filters.status === 'ARCHIVE') {
        clauses.push('i.creator_id = ?');
        clauses.push(filters.status === 'OPEN' ? 'i.end_date > ?' : 'i.end_date <= ?');
        params.push(userId, Date.now());
    }
    db.each('SELECT ' + listColumns + joinedItems +
        (clauses.length ? ' WHERE ' + clauses.join(' AND ') : '') + ' ORDER BY i.item_id ASC LIMIT ? OFFSET ?',
        [...params, filters.limit, filters.offset], done);
}

function userLists(userId, done) {
    const now = Date.now();
    const base = 'SELECT ' + listColumns + joinedItems;
    db.each(base + ' WHERE i.creator_id = ? AND i.end_date > ? ORDER BY i.item_id', [userId, now], (error, selling) => {
        if (error) return done(error);
        db.each(base + ' WHERE i.end_date > ? AND EXISTS (SELECT 1 FROM bids b WHERE b.item_id = i.item_id AND b.user_id = ?) ORDER BY i.item_id',
            [now, userId], (failure, bidding_on) => {
                if (failure) return done(failure);
                db.each(base + ' WHERE i.end_date <= ? AND (i.creator_id = ? OR EXISTS (SELECT 1 FROM bids b WHERE b.item_id = i.item_id AND b.user_id = ?)) ORDER BY i.item_id',
                    [now, userId, userId], (problem, auctions_ended) => {
                        if (problem) return done(problem);
                        done(null, { selling, bidding_on, auctions_ended });
                    });
            });
    });
}

module.exports = { find, create, highestBid, bidHistory, bid, search, userLists };
