'use strict';
const images = require('../models/image.server.models');
const validation = require('../lib/validation');
const { HttpError } = require('../lib/http');
function upload(req, res, next) {
    const bytes = req.body;
    const mime = req.headers['content-type']?.split(';')[0];
    const valid = Buffer.isBuffer(bytes) && bytes.length > 12 && (
        (mime === 'image/jpeg' && bytes[0] === 255 && bytes[1] === 216 && bytes[2] === 255 && bytes[bytes.length - 2] === 255 && bytes[bytes.length - 1] === 217) ||
        (mime === 'image/png' && bytes.subarray(0, 8).equals(Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]))) ||
        (mime === 'image/webp' && bytes.toString('ascii', 0, 4) === 'RIFF' && bytes.toString('ascii', 8, 12) === 'WEBP'));
    if (!valid) return next(new HttpError(400, 'Upload a valid JPEG, PNG or WebP image (maximum 2 MB).'));
    images.create(req.auth.user_id, mime, bytes, (error, value) => error ? next(error) : res.status(201).json(value));
}
function read(req, res, next) {
    images.forItem(validation.id(req.params.item_id), (error, image) => {
        if (error) return next(error);
        if (!image) return next(new HttpError(404, 'No seller image is available for this auction.'));
        res.set({ 'Content-Type': image.mime, 'X-Content-Type-Options': 'nosniff', 'Cache-Control': 'public, max-age=86400' }).send(image.content);
    });
}
module.exports = { upload, read };
