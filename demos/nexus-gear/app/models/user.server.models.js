'use strict';

const crypto = require('crypto');
const db = require('../lib/database');

const hash = (password, salt, done) =>
    crypto.pbkdf2(password, Buffer.from(salt, 'hex'), 100000, 32, 'sha256', done);

function create(user, done) {
    const salt = crypto.randomBytes(32).toString('hex');
    hash(user.password, salt, (error, password) => {
        if (error) return done(error);
        db.run('INSERT INTO users (first_name, last_name, email, password, salt) VALUES (?,?,?,?,?)',
            [user.first_name, user.last_name, user.email, password.toString('hex'), salt], done);
    });
}

function verify(email, password, done) {
    db.get('SELECT user_id, password, salt FROM users WHERE email = ?', [email], (error, user) => {
        if (error) return done(error);
        if (!user) return done(null, null);
        const expected = Buffer.from(user.password, 'hex');
        hash(password, user.salt, (failure, actual) => {
            if (failure) return done(failure);
            const matches = actual.length === expected.length && crypto.timingSafeEqual(actual, expected);
            done(null, matches ? user.user_id : null);
        });
    });
}

function session(userId, done) {
    // Conditional UPDATE preserves one token across concurrent login requests.
    db.run("UPDATE users SET session_token = COALESCE(NULLIF(session_token, ''), ?) WHERE user_id = ?",
        [crypto.randomBytes(32).toString('hex'), userId], error => {
            if (error) return done(error);
            db.get('SELECT user_id, session_token FROM users WHERE user_id = ?', [userId], done);
        });
}

const byToken = (token, done) => db.get('SELECT user_id FROM users WHERE session_token = ?', [token], done);
const logout = (token, done) => db.run('UPDATE users SET session_token = NULL WHERE session_token = ?', [token], done);
const profile = (userId, done) => db.get('SELECT user_id, first_name, last_name FROM users WHERE user_id = ?', [userId], done);

module.exports = { create, verify, session, byToken, logout, profile };
