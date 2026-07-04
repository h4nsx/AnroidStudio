const express = require('express');
const sqlite3 = require('sqlite3');
const app = express();
app.listen(3001, () => {
    console.log('Test server running');
});
