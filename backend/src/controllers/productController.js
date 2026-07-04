const { query, queryGet } = require('../utils/db');

exports.getProducts = async (req, res) => {
    try {
        const search = req.query.q;
        let sql = 'SELECT Products.* FROM Products';
        let params = [];
        
        if (search) {
            sql += ' LEFT JOIN Categories ON Products.categoryId = Categories.id WHERE Products.name LIKE ? OR Categories.name LIKE ?';
            params.push(`%${search}%`, `%${search}%`);
        }
        
        const products = await query(sql, params);
        res.json({ success: true, products });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.getProductDetail = async (req, res) => {
    try {
        const productId = req.params.id;
        const product = await queryGet('SELECT * FROM Products WHERE id = ?', [productId]);
        
        if (!product) return res.status(404).json({ success: false, message: 'Product not found' });
        
        // Format price to return numeric value explicitly if needed
        product.price = Number(product.price);
        
        res.json({ success: true, product });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.rateProduct = async (req, res) => {
    try {
        const productId = req.params.id;
        const { rating } = req.body;
        
        if (!rating || rating < 1 || rating > 5) {
            return res.status(400).json({ success: false, message: 'Invalid rating value' });
        }
        
        const product = await queryGet('SELECT * FROM Products WHERE id = ?', [productId]);
        if (!product) return res.status(404).json({ success: false, message: 'Product not found' });
        
        const currentRating = product.rating || 5.0;
        const currentReviews = product.reviews || 0;
        
        const newReviews = currentReviews + 1;
        const newRating = ((currentRating * currentReviews) + Number(rating)) / newReviews;
        
        await query('UPDATE Products SET rating = ?, reviews = ? WHERE id = ?', [newRating, newReviews, productId]);
        
        res.json({ success: true, message: 'Rating submitted successfully', newRating, newReviews });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};
