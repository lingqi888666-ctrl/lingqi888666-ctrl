'use strict';
const controller = require('../controllers/user.server.controllers');
const { route } = require('../lib/http');
const { isAuthenticated } = require('../lib/auth');

module.exports = app => {
    app.post('/users', route(controller.register));
    app.post('/login', route(controller.login));
    app.post('/logout', isAuthenticated, route(controller.logout));
    app.get('/users/:user_id', route(controller.profile));
};
