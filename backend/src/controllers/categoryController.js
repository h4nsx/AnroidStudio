const { query } = require('../utils/db');

exports.getCategories = async (req, res) => {
    try {
        const categories = await query('SELECT * FROM Categories');
        res.json({ success: true, categories });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};
