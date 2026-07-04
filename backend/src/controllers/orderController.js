const { query, execute, db } = require('../utils/db');

exports.checkout = async (req, res) => {
    const { address, paymentMethod = 'COD' } = req.body;
    
    if (!address) {
        return res.status(400).json({ success: false, message: 'Address is required' });
    }

    try {
        // Start transaction
        await execute('BEGIN TRANSACTION');

        const cartItems = await query('SELECT * FROM Cart WHERE userId = ?', [req.user.id]);
        
        if (cartItems.length === 0) {
            await execute('ROLLBACK');
            return res.status(400).json({ success: false, message: 'Cart is empty' });
        }

        let totalAmount = 0;
        cartItems.forEach(item => {
            totalAmount += item.quantity * item.price;
        });

        const date = new Date().toISOString();
        const orderResult = await execute(
            'INSERT INTO Orders (userId, date, totalAmount, status, address, paymentMethod) VALUES (?, ?, ?, ?, ?, ?)',
            [req.user.id, date, totalAmount, 'PENDING', address, paymentMethod]
        );
        const orderId = orderResult.lastID;

        for (const item of cartItems) {
            await execute(
                'INSERT INTO OrderDetails (orderId, productId, quantity, price) VALUES (?, ?, ?, ?)',
                [orderId, item.productId, item.quantity, item.price]
            );
        }

        await execute('DELETE FROM Cart WHERE userId = ?', [req.user.id]);

        await execute('COMMIT');

        res.json({ success: true, message: 'Order placed successfully', orderId });
    } catch (err) {
        // Safely rollback
        try {
            await execute('ROLLBACK');
        } catch (rollbackErr) {
            console.error('Rollback error', rollbackErr);
        }
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.getOrders = async (req, res) => {
    try {
        const orders = await query('SELECT * FROM Orders WHERE userId = ? ORDER BY date DESC', [req.user.id]);
        for (const order of orders) {
            order.items = await query(
                `SELECT od.*, p.name, p.image 
                 FROM OrderDetails od 
                 JOIN Products p ON od.productId = p.id 
                 WHERE od.orderId = ?`, 
                [order.id]
            );
        }
        res.json({ success: true, orders });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};
