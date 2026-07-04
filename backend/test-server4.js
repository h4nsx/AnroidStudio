require('dotenv').config();
const express = require('express');
const app = express();
const PORT = 3000;
require('./src/config/database');
const server = app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
});
server.on('error', (err) => {
    console.log('SERVER ERROR:', err.message);
});
