'use strict';

// Test-only bootstrap: production routes and parsers, independent port and cwd.
// The course server.js fixes port 3333 and cannot be imported without listening.
const express = require('express');
const bodyParser = require('body-parser');
const cors = require('cors');
const { ready } = require('../lib/database');
const db = require('../../database');
const app = express();
app.use(cors());
app.use(bodyParser.urlencoded({ extended: false }));
app.use(bodyParser.json());
require('../routes/user.server.routes')(app);
require('../routes/core.server.routes')(app);
require('../routes/question.server.routes')(app);
app.use((req, res) => res.sendStatus(404));

ready.then(() => {
    const server = app.listen(0, '127.0.0.1', () => process.send({ port: server.address().port }));
    process.on('message', message => {
        if (message === 'stop') server.close(() => db.close(() => process.exit(0)));
        if (message?.type === 'readOnly') {
            db.run(message.enabled ? 'PRAGMA query_only = ON' : 'PRAGMA query_only = OFF', error =>
                process.send({ requestId: message.requestId, error: error?.message }));
        }
    });
}).catch(error => { console.error(error); process.exit(1); });
