const sqlite3 = require('sqlite3').verbose();
const path = require('path');

// Connect to SQLite database (creates the file if it doesn't exist)
const dbPath = path.resolve(__dirname, '../../database.sqlite');
const db = new sqlite3.Database(dbPath, (err) => {
    if (err) {
        console.error('Error connecting to database:', err.message);
    } else {
        console.log('Connected to the SQLite database.');
        createTables();
    }
});

// Create tables based on the schema
function createTables() {
    db.serialize(() => {
        // Users Table
        db.run(`CREATE TABLE IF NOT EXISTS Users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            email TEXT NOT NULL UNIQUE,
            phone TEXT,
            password TEXT NOT NULL,
            avatar TEXT
        )`);

        // Categories Table
        db.run(`CREATE TABLE IF NOT EXISTS Categories (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            image TEXT
        )`);

        // Products Table
        db.run(`CREATE TABLE IF NOT EXISTS Products (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            price REAL NOT NULL,
            image TEXT,
            description TEXT,
            categoryId INTEGER,
            FOREIGN KEY (categoryId) REFERENCES Categories (id) ON DELETE SET NULL
        )`, () => {
            // Alter columns if they do not exist programmatically
            db.run("ALTER TABLE Products ADD COLUMN rating REAL DEFAULT 5.0", () => {
                db.run("UPDATE Products SET rating = 4.8 WHERE id = 1");
                db.run("UPDATE Products SET rating = 4.5 WHERE id = 2");
                db.run("UPDATE Products SET rating = 4.9 WHERE id = 3");
                db.run("UPDATE Products SET rating = 4.7 WHERE id = 4");
                db.run("UPDATE Products SET rating = 4.6 WHERE id = 5");
                db.run("UPDATE Products SET rating = 4.9 WHERE id = 6");
                db.run("UPDATE Products SET rating = 4.2 WHERE id = 7");
                db.run("UPDATE Products SET rating = 3.8 WHERE id = 8");
                db.run("UPDATE Products SET rating = 4.0 WHERE id = 9");
                db.run("UPDATE Products SET rating = 4.4 WHERE id = 10");
            });
            db.run("ALTER TABLE Products ADD COLUMN reviews INTEGER DEFAULT 12", () => {
                db.run("UPDATE Products SET reviews = 124 WHERE id = 1");
                db.run("UPDATE Products SET reviews = 89 WHERE id = 2");
                db.run("UPDATE Products SET reviews = 210 WHERE id = 3");
                db.run("UPDATE Products SET reviews = 56 WHERE id = 4");
                db.run("UPDATE Products SET reviews = 32 WHERE id = 5");
                db.run("UPDATE Products SET reviews = 150 WHERE id = 6");
                db.run("UPDATE Products SET reviews = 45 WHERE id = 7");
                db.run("UPDATE Products SET reviews = 18 WHERE id = 8");
                db.run("UPDATE Products SET reviews = 72 WHERE id = 9");
                db.run("UPDATE Products SET reviews = 110 WHERE id = 10");
            });
            db.run("ALTER TABLE Products ADD COLUMN badgeType TEXT DEFAULT 'NONE'", () => {
                db.run("UPDATE Products SET badgeType = 'HOT' WHERE id = 1");
                db.run("UPDATE Products SET badgeType = 'SALE' WHERE id = 2");
                db.run("UPDATE Products SET badgeType = 'NEW' WHERE id = 3");
                db.run("UPDATE Products SET badgeType = 'LIMITED' WHERE id = 4");
                db.run("UPDATE Products SET badgeType = 'NONE' WHERE id = 5");
                db.run("UPDATE Products SET badgeType = 'HOT' WHERE id = 6");
                db.run("UPDATE Products SET badgeType = 'NONE' WHERE id = 7");
                db.run("UPDATE Products SET badgeType = 'SALE' WHERE id = 8");
                db.run("UPDATE Products SET badgeType = 'NONE' WHERE id = 9");
                db.run("UPDATE Products SET badgeType = 'NEW' WHERE id = 10");
            });
        });

        // Cart Table
        db.run(`CREATE TABLE IF NOT EXISTS Cart (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            userId INTEGER,
            productId INTEGER,
            quantity INTEGER DEFAULT 1,
            price REAL NOT NULL,
            FOREIGN KEY (userId) REFERENCES Users (id) ON DELETE CASCADE,
            FOREIGN KEY (productId) REFERENCES Products (id) ON DELETE CASCADE
        )`);

        // Orders Table
        db.run(`CREATE TABLE IF NOT EXISTS Orders (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            userId INTEGER,
            date TEXT,
            totalAmount REAL,
            status TEXT,
            address TEXT,
            paymentMethod TEXT,
            FOREIGN KEY (userId) REFERENCES Users (id) ON DELETE CASCADE
        )`);

        // OrderDetails Table
        db.run(`CREATE TABLE IF NOT EXISTS OrderDetails (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            orderId INTEGER,
            productId INTEGER,
            quantity INTEGER,
            price REAL,
            FOREIGN KEY (orderId) REFERENCES Orders (id) ON DELETE CASCADE,
            FOREIGN KEY (productId) REFERENCES Products (id) ON DELETE CASCADE
        )`);
        
        console.log('Database tables verified/created successfully.');
    });
}

module.exports = db;
