'use strict';
const path = require('node:path');
const { existsSync } = require('node:fs');
const root = path.resolve(__dirname, '../..');
// The coursework archive keeps backend/ and frontend/ as sibling folders.
const nested = path.join(root, 'frontend');
const frontend = existsSync(path.join(nested, 'package.json')) ? nested : path.resolve(root, '../frontend');
module.exports = { root, frontend };
