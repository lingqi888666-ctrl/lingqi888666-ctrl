'use strict';

const items = require('../models/core.server.models');
const categories = require('../models/category.server.models');
const images = require('../models/image.server.models');
const validation = require('../lib/validation');
const { checkContent } = require('../lib/profanity');
const { HttpError } = require('../lib/http');

function requireItem(value, done) {
    items.find(validation.id(value), (error, item) => {
        if (error) return done(error);
        if (!item) return done(new HttpError(404, 'Item not found.'));
        done(null, item);
    });
}

function create(req, res, next) {
    const payload = validation.body('item', req.body);
    checkContent(payload, ['name', 'description']);
    items.create(payload, req.auth.user_id, (error, item) => {
        if (error) return next(error);
        res.status(201).json({ item_id: item.id });
    });
}

function details(req, res, next) {
    requireItem(req.params.item_id, (error, item) => {
        if (error) return next(error);
        items.highestBid(item.item_id, (failure, bid) => {
            if (failure) return next(failure);
            categories.forItem(item.item_id, (error, assigned) => {
                if (error) return next(error);
                images.hasImage(item.item_id, (error, image) => {
                    if (error) return next(error);
                    res.json({ ...item, ...(assigned.length ? { categories: assigned } : {}),
                        ...(image ? { image_url: `/item/${item.item_id}/image` } : {}), current_bid: bid ? bid.amount : item.starting_bid,
                        current_bid_holder: bid ? { user_id: bid.user_id, first_name: bid.first_name, last_name: bid.last_name } : null });
                });
            });
        });
    });
}

function bid(req, res, next) {
    const payload = validation.body('bid', req.body);
    requireItem(req.params.item_id, (error, item) => {
        if (error) return next(error);
        if (item.creator_id === req.auth.user_id) return next(new HttpError(403, 'You cannot bid on your own item.'));
        items.bid(item.item_id, req.auth.user_id, payload.amount, (failure, result) => {
            if (failure) return next(failure);
            if (!result.changes) return next(new HttpError(400, 'The auction must be open and your bid must exceed the current bid.'));
            res.sendStatus(201);
        });
    });
}

function history(req, res, next) {
    requireItem(req.params.item_id, (error, item) => {
        if (error) return next(error);
        items.bidHistory(item.item_id, (failure, history) => {
            if (failure) return next(failure);
            res.json(history);
        });
    });
}

function validateSearch(req, res, next) {
    req.searchFilters = validation.query(req.query);
    next();
}

function search(req, res, next) {
    items.search(req.searchFilters, req.auth?.user_id, (error, results) => {
        if (error) return next(error);
        res.json(results);
    });
}

function listCategories(req, res, next) {
    categories.list((error, rows) => error ? next(error) : res.json(rows));
}

module.exports = { create, details, bid, history, validateSearch, search, requireItem, listCategories };
