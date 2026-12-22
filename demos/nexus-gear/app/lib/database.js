'use strict';

// Preserve the provided database/schema, and wait for its asynchronous CREATEs.
const db = require('../../database');
db.configure('busyTimeout', 5000);

const ready = new Promise((resolve, reject) => {
    const deadline = Date.now() + 5000;
    function check() {
        db.get("SELECT COUNT(*) AS count FROM sqlite_master WHERE type = 'table' AND name IN ('users','items','bids','questions')", [], (err, row) => {
            if (err) return reject(err);
            if (row.count === 4) {
                return db.exec(`PRAGMA foreign_keys = ON;
                    CREATE TABLE IF NOT EXISTS categories (
                        category_id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE);
                    CREATE TABLE IF NOT EXISTS item_categories (
                        item_id INTEGER NOT NULL REFERENCES items(item_id) ON DELETE CASCADE,
                        category_id INTEGER NOT NULL REFERENCES categories(category_id),
                        PRIMARY KEY (item_id, category_id));
                    CREATE INDEX IF NOT EXISTS category_items ON item_categories(category_id, item_id);
                    CREATE TABLE IF NOT EXISTS item_images (
                        image_id TEXT PRIMARY KEY, uploaded_by INTEGER NOT NULL REFERENCES users(user_id),
                        item_id INTEGER UNIQUE REFERENCES items(item_id) ON DELETE CASCADE,
                        mime TEXT NOT NULL, content BLOB NOT NULL, created_at INTEGER NOT NULL);`, error => {
                    if (error) return reject(error);
                    const names = ['Consoles', 'PC Components', 'Graphics Cards', 'Processors', 'Memory / RAM',
                        'Storage', 'Mouse', 'Keyboard', 'Monitors', 'Audio', 'Controllers', 'Streaming Gear', 'Accessories'];
                    const statement = db.prepare('INSERT OR IGNORE INTO categories (category_id, name) VALUES (?, ?)');
                    let failed;
                    names.forEach((name, index) => statement.run(index + 1, name, error => { if (error) failed = error; }));
                    statement.finalize(error => error || failed ? reject(error || failed) : resolve());
                });
            }
            if (Date.now() >= deadline) return reject(new Error('Database initialization timed out'));
            setTimeout(check, 20);
        });
    }
    check();
});
ready.catch(error => console.error('Database initialization failed:', error.message));

// Queue operations so unrelated requests cannot enter another request's transaction.
let queue = Promise.resolve();
function scheduled(operation, done) {
    let completed = false;
    const notify = (...args) => {
        if (completed) return;
        completed = true;
        done(...args);
    };
    queue = queue.then(() => ready).then(() => new Promise(resolve => {
        const finish = (...args) => { resolve(); notify(...args); };
        try { operation(finish); } catch (error) { finish(error); }
    })).catch(error => notify(error));
}

function get(sql, params, done) {
    scheduled(finish => db.get(sql, params, finish), done);
}

function each(sql, params, done) {
    scheduled(complete => {
        const rows = [];
        let completed = false;
        const finish = (error, value) => {
            if (completed) return;
            completed = true;
            complete(error, value);
        };
        db.each(sql, params, (error, row) => {
            if (error) finish(error);
            else rows.push(row);
        }, error => finish(error, error ? undefined : rows));
    }, done);
}

function run(sql, params, done) {
    scheduled(finish => db.run(sql, params, function (error) {
        if (error) return finish(error);
        finish(null, { id: this.lastID, changes: this.changes });
    }), done);
}

function transaction(work, done) {
    scheduled(finish => {
        db.run('BEGIN IMMEDIATE', error => {
            if (error) return finish(error);
            const connection = {
                get: (sql, params, callback) => db.get(sql, params, callback),
                run: (sql, params, callback) => db.run(sql, params, function (error) {
                    callback(error, error ? undefined : { id: this.lastID, changes: this.changes });
                })
            };
            const complete = (error, value) => db.run(error ? 'ROLLBACK' : 'COMMIT', failure => {
                if (!error && failure) return db.run('ROLLBACK', () => finish(failure));
                finish(error || failure, value);
            });
            try { work(connection, complete); } catch (error) { complete(error); }
        });
    }, done);
}

module.exports = { ready, get, each, run, transaction };
