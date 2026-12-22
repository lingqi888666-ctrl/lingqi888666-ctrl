'use strict';

// One foreground launcher for the existing API and Vite app. No database reset.
const { spawn } = require('node:child_process');
const { existsSync } = require('node:fs');
const net = require('node:net');
const path = require('node:path');
const { root, frontend } = require('../lib/paths');
const children = [];
let stopping = false;

const services = [
  { name: 'API', port: 3333, cwd: root, args: ['server.js'], matches: body => {
    try { return JSON.parse(body).status === 'Alive'; } catch { return false; }
  } },
  { name: 'Frontend', port: 5173, cwd: frontend,
    args: ['node_modules/vite/bin/vite.js', '--host', '127.0.0.1', '--port', '5173', '--strictPort'],
    matches: body => body.includes('<title>NEXUS GEAR') }
];

function listening(port) {
  return new Promise(resolve => {
    const socket = net.createConnection({ host: '127.0.0.1', port });
    let finished = false;
    function finish(value) {
      if (finished) return;
      finished = true;
      socket.destroy();
      resolve(value);
    }
    socket.setTimeout(1000);
    socket.once('connect', () => finish(true));
    socket.once('error', () => finish(false));
    socket.once('timeout', () => finish(false));
  });
}

async function healthy(service) {
  try {
    const response = await fetch(`http://127.0.0.1:${service.port}/`, { signal: AbortSignal.timeout(1500) });
    return response.ok && service.matches(await response.text());
  } catch { return false; }
}

function stop(code) {
  if (stopping) return;
  stopping = true;
  for (const child of children) if (child.exitCode === null) child.kill();
  process.exitCode = code;
}

async function start(service) {
  if (await listening(service.port)) {
    if (!await healthy(service)) throw new Error(`Port ${service.port} is occupied by another or unhealthy service. Close it before retrying.`);
    console.log(`${service.name} is already running; reusing port ${service.port}.`);
    return;
  }
  console.log(`Starting ${service.name} on port ${service.port}...`);
  const child = spawn(process.execPath, service.args, { cwd: service.cwd, stdio: 'inherit', windowsHide: true });
  children.push(child);
  child.once('error', error => { console.error(error.message); stop(1); });
  child.once('exit', (code, signal) => {
    if (!stopping) {
      console.error(`${service.name} stopped (${signal || code}). Restart with npm run start:local.`);
      stop(1);
    }
  });
  for (let attempt = 0; attempt < 40 && !stopping; attempt++) {
    if (await healthy(service)) return;
    await new Promise(resolve => setTimeout(resolve, 250));
  }
  throw new Error(`${service.name} did not become ready. Check the output above.`);
}

process.on('SIGINT', () => stop(0));
process.on('SIGTERM', () => stop(0));

(async () => {
  if (!existsSync(path.join(root, 'node_modules/express')) || !existsSync(path.join(frontend, 'node_modules/vite'))) {
    throw new Error(`Install dependencies first: run npm ci in ${root} and in ${frontend}.`);
  }
  for (const service of services) await start(service);
  console.log('\nNEXUS GEAR is ready: http://127.0.0.1:5173/');
  console.log('Keep this window open while using the site. Press Ctrl+C to stop services started here.');
})().catch(error => { console.error(error.message); stop(1); });
