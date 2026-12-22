'use strict';
const controller = require('../controllers/question.server.controllers');
const { route, errorHandler } = require('../lib/http');
const { isAuthenticated } = require('../lib/auth');

module.exports = app => {
    app.get('/item/:item_id/question', route(controller.list));
    app.post('/item/:item_id/question', isAuthenticated, route(controller.ask));
    app.post('/question/:question_id', isAuthenticated, route(controller.answer));
    // Registered last so Express also routes upstream body-parser errors here.
    app.use(errorHandler);
};
