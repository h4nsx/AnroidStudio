const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const { queryGet, execute } = require('../utils/db');

exports.login = async (req, res) => {
    try {
        const { email, password } = req.body;
        if (!email || !password) return res.status(400).json({ success: false, message: 'Please provide email and password' });

        const user = await queryGet('SELECT * FROM Users WHERE email = ?', [email]);
        if (!user) return res.status(400).json({ success: false, message: 'Invalid credentials' });

        const isMatch = await bcrypt.compare(password, user.password);
        if (!isMatch) return res.status(400).json({ success: false, message: 'Invalid credentials' });

        const payload = { user: { id: user.id } };
        const token = jwt.sign(payload, process.env.JWT_SECRET || 'secret123', { expiresIn: '7d' });

        res.json({
            success: true,
            token,
            user: { id: user.id, name: user.name, email: user.email, phone: user.phone, avatar: user.avatar }
        });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.register = async (req, res) => {
    try {
        const { name, email, password, phone } = req.body;
        if (!name || !email || !password) return res.status(400).json({ success: false, message: 'Please fill all required fields' });

        const existingUser = await queryGet('SELECT * FROM Users WHERE email = ?', [email]);
        if (existingUser) return res.status(400).json({ success: false, message: 'Email already exists' });

        const salt = await bcrypt.genSalt(10);
        const hashedPassword = await bcrypt.hash(password, salt);

        const result = await execute(
            'INSERT INTO Users (name, email, phone, password) VALUES (?, ?, ?, ?)',
            [name, email, phone || null, hashedPassword]
        );

        res.status(201).json({ success: true, message: 'User registered successfully', userId: result.lastID });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.forgotPassword = async (req, res) => {
    try {
        const { email, newPassword } = req.body;
        if (!email || !newPassword) return res.status(400).json({ success: false, message: 'Please provide email and new password' });

        const user = await queryGet('SELECT * FROM Users WHERE email = ?', [email]);
        if (!user) return res.status(404).json({ success: false, message: 'User not found' });

        const salt = await bcrypt.genSalt(10);
        const hashedPassword = await bcrypt.hash(newPassword, salt);

        await execute('UPDATE Users SET password = ? WHERE email = ?', [hashedPassword, email]);

        res.json({ success: true, message: 'Password updated successfully' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

exports.verifyEmail = async (req, res) => {
    try {
        const { email } = req.body;
        if (!email) return res.status(400).json({ success: false, message: 'Please provide email' });

        const user = await queryGet('SELECT * FROM Users WHERE email = ?', [email]);
        if (!user) return res.status(404).json({ success: false, message: 'User not found' });

        res.json({ success: true, message: 'Email exists' });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
};

