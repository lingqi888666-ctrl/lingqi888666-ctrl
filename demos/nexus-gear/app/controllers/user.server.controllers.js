'use strict';

const users = require('../models/user.server.models');
const items = require('../models/core.server.models');
const validation = require('../lib/validation');
const { HttpError } = require('../lib/http');

function register(req, res, next) {
    const user = validation.body('user', req.body);
    users.create(user, (error, result) => {
        if (error?.code === 'SQLITE_CONSTRAINT') {
            return next(new HttpError(400, 'An account with this email already exists.'));
        }
        if (error) return next(error);
        res.status(201).json({ user_id: result.id });
    });
}

function login(req, res, next) {
    const credentials = validation.body('login', req.body);
    users.verify(credentials.email, credentials.password, (error, userId) => {
        if (error) return next(error);
        if (!userId) return next(new HttpError(400, 'Invalid email or password.'));
        users.session(userId, (failure, session) => {
            if (failure) return next(failure);
            res.status(200).json(session);
        });
    });
}

function logout(req, res, next) {
    users.logout(req.auth.token, error => {
        if (error) return next(error);
        res.sendStatus(200);
    });
}

function profile(req, res, next) {
    const userId = validation.id(req.params.user_id);
    users.profile(userId, (error, user) => {
        if (error) return next(error);
        if (!user) return next(new HttpError(404, 'User not found.'));
        items.userLists(userId, (failure, lists) => {
            if (failure) return next(failure);
            res.json({ ...user, ...lists });
        });
    });
}

module.exports = { register, login, logout, profile };
