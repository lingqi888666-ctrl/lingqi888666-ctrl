'use strict';

const questions = require('../models/question.server.models');
const { requireItem } = require('./core.server.controllers');
const validation = require('../lib/validation');
const { checkContent } = require('../lib/profanity');
const { HttpError } = require('../lib/http');

function list(req, res, next) {
    requireItem(req.params.item_id, (error, item) => {
        if (error) return next(error);
        questions.list(item.item_id, (failure, questions) => {
            if (failure) return next(failure);
            res.json(questions);
        });
    });
}

function ask(req, res, next) {
    const payload = validation.body('question', req.body);
    checkContent(payload, ['question_text']);
    requireItem(req.params.item_id, (error, item) => {
        if (error) return next(error);
        if (item.creator_id === req.auth.user_id) return next(new HttpError(403, 'You cannot ask a question on your own item.'));
        questions.create(item.item_id, req.auth.user_id, payload.question_text, failure => {
            if (failure) return next(failure);
            res.sendStatus(200);
        });
    });
}

function answer(req, res, next) {
    const payload = validation.body('answer', req.body);
    checkContent(payload, ['answer_text']);
    questions.find(validation.id(req.params.question_id), (error, question) => {
        if (error) return next(error);
        if (!question) return next(new HttpError(404, 'Question not found.'));
        if (question.creator_id !== req.auth.user_id) return next(new HttpError(403, 'Only the seller can answer this question.'));
        questions.answer(question.question_id, payload.answer_text, failure => {
            if (failure) return next(failure);
            res.sendStatus(200);
        });
    });
}

module.exports = { list, ask, answer };
