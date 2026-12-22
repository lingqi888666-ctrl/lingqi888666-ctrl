'use strict';
const controller = require('../controllers/core.server.controllers');
const { route } = require('../lib/http');
const { isAuthenticated, searchAuthentication } = require('../lib/auth');
const images = require('../controllers/image.server.controllers');
const express = require('express');

module.exports = app => {
    app.get('/categories', route(controller.listCategories));
    app.post('/images', isAuthenticated, express.raw({ type: ['image/jpeg', 'image/png', 'image/webp'], limit: '2mb' }), route(images.upload));
    app.get('/item/:item_id/image', route(images.read));
    app.get('/search', route(controller.validateSearch), searchAuthentication, route(controller.search));
    app.post('/item', isAuthenticated, route(controller.create));
    app.get('/item/:item_id', route(controller.details));
    app.post('/item/:item_id/bid', isAuthenticated, route(controller.bid));
    app.get('/item/:item_id/bid', route(controller.history));
};
