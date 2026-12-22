'use strict';

class HttpError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

const route = handler => (req, res, next) => Promise.resolve().then(() => handler(req, res, next)).catch(next);
const fail = (status, message) => { throw new HttpError(status, message); };

function errorHandler(err, req, res, next) {
    if (res.headersSent) return next(err);
    if (err instanceof HttpError) return res.status(err.status).json({ error_message: err.message });
    if (err.type === 'entity.parse.failed') return res.status(400).json({ error_message: 'Invalid JSON request body.' });
    if (err.type === 'entity.too.large') return res.status(400).json({ error_message: 'Request body is too large.' });
    console.error('Request failed:', err.message);
    return res.status(500).json({ error_message: 'An unexpected server error occurred.' });
}

module.exports = { HttpError, route, fail, errorHandler };
