process.on('exit', (code) => console.log('EXITING:', code));
process.on('beforeExit', () => console.log('BEFORE EXIT'));
process.on('uncaughtException', (err) => console.log('UNCAUGHT:', err));
process.on('unhandledRejection', (err) => console.log('UNHANDLED:', err));
require('./src/server.js');
