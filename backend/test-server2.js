require('dotenv').config();
const express = require('express');
const app = express();
const PORT = 3000;
const server = app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
    console.log('Server ref count?', server._handle ? server._handle.hasRef() : 'no handle');
});
