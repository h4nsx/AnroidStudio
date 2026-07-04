const net = require('net');
const s1 = net.createServer();
s1.listen(3002, () => {
    console.log('Server 1 running');
    const s2 = net.createServer();
    s2.on('error', (err) => console.log('S2 ERROR:', err.message));
    s2.listen(3002, () => {
        console.log('Server 2 running?');
    });
});
