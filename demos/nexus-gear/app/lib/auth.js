'use strict';

const users = require('../models/user.server.models');
const { HttpError } = require('./http');

function authentication(status) {
    return function (req, res, next) {
        const token = req.get('X-Authorization');
        if (!token || !/^[a-f0-9]{64}$/.test(token)) {
            return next(new HttpError(status, 'A valid session token is required.'));
        }
        users.byToken(token, (error, user) => {
            if (error) return next(error);
            if (!user) return next(new HttpError(status, 'A valid session token is required.'));
            req.auth = { user_id: user.user_id, token };
            next();
        });
    };
}

const isAuthenticated = authentication(401);
const authenticateSearch = authentication(400);
function searchAuthentication(req, res, next) {
    // Public searches remain public; personal status filters use Swagger's 400.
    if (!req.searchFilters.status) return next();
    authenticateSearch(req, res, next);
}

module.exports = { isAuthenticated, searchAuthentication };
