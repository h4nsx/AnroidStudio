const { queryGet, execute } = require('../utils/db');

exports.getProfile = async (req, res) => {
    try {
        const user = await queryGet('SELECT id, name, email, phone, avatar FROM Users WHERE id = ?', [req.user.id]);
        if (!user) return res.status(404).json({ success: false, message: 'User not found' });
        
        res.json({ success: true, user });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.updateProfile = async (req, res) => {
    try {
        const { name, phone, avatar } = req.body;
        
        await execute(
            'UPDATE Users SET name = COALESCE(?, name), phone = COALESCE(?, phone), avatar = COALESCE(?, avatar) WHERE id = ?',
            [name, phone, avatar, req.user.id]
        );
        
        const updatedUser = await queryGet('SELECT id, name, email, phone, avatar FROM Users WHERE id = ?', [req.user.id]);
        res.json({ success: true, message: 'Profile updated successfully', user: updatedUser });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};
