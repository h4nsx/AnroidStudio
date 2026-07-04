const { query, queryGet, execute } = require('../utils/db');

exports.getCart = async (req, res) => {
    try {
        const sql = `
            SELECT c.id as cartId, c.quantity, c.price as cartPrice, 
                   p.id as productId, p.name, p.image, p.price as productPrice
            FROM Cart c
            JOIN Products p ON c.productId = p.id
            WHERE c.userId = ?
        `;
        const cartItems = await query(sql, [req.user.id]);
        
        let total = 0;
        cartItems.forEach(item => {
            total += item.quantity * item.cartPrice;
        });
        
        res.json({ success: true, cartItems, total });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.addToCart = async (req, res) => {
    try {
        const { productId, quantity = 1 } = req.body;
        
        const product = await queryGet('SELECT * FROM Products WHERE id = ?', [productId]);
        if (!product) return res.status(404).json({ success: false, message: 'Product not found' });
        
        const existingCartItem = await queryGet('SELECT * FROM Cart WHERE userId = ? AND productId = ?', [req.user.id, productId]);
        
        if (existingCartItem) {
            const newQuantity = existingCartItem.quantity + quantity;
            await execute('UPDATE Cart SET quantity = ? WHERE id = ?', [newQuantity, existingCartItem.id]);
        } else {
            await execute(
                'INSERT INTO Cart (userId, productId, quantity, price) VALUES (?, ?, ?, ?)',
                [req.user.id, productId, quantity, product.price]
            );
        }
        
        res.json({ success: true, message: 'Added to cart successfully' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.updateCart = async (req, res) => {
    try {
        const cartId = req.params.id;
        const { quantity } = req.body;
        
        if (quantity <= 0) {
            await execute('DELETE FROM Cart WHERE id = ? AND userId = ?', [cartId, req.user.id]);
            return res.json({ success: true, message: 'Item removed from cart' });
        }
        
        const result = await execute('UPDATE Cart SET quantity = ? WHERE id = ? AND userId = ?', [quantity, cartId, req.user.id]);
        if (result.changes === 0) return res.status(404).json({ success: false, message: 'Cart item not found' });
        
        res.json({ success: true, message: 'Cart updated successfully' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.removeFromCart = async (req, res) => {
    try {
        const cartId = req.params.id;
        const result = await execute('DELETE FROM Cart WHERE id = ? AND userId = ?', [cartId, req.user.id]);
        if (result.changes === 0) return res.status(404).json({ success: false, message: 'Cart item not found' });
        
        res.json({ success: true, message: 'Item removed from cart' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};
