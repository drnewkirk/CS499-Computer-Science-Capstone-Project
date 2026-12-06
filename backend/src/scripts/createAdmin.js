/*
 * createAdmin.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 3, 2026
 *
 * Description: Initializes the first administrator account in MongoDB,
 * securely hashes the account password, and prevents duplicate creation.
 */
const bcrypt = require('bcryptjs');
const {
    connectToDatabase,
    getDatabase,
    closeDatabase
} = require('../config/database');

const { ensureUserIndexes } = require('../models/userModel');

async function createAdmin() {
    const username = 'admin';
    const password = process.env.ADMIN_INITIAL_PASSWORD;

    if (!password) {
        throw new Error('ADMIN_INITIAL_PASSWORD environment variable is required');
    }

    await connectToDatabase();

    const db = getDatabase();
    const users = db.collection('users');

    await ensureUserIndexes();

    const existingAdmin = await users.findOne({ username });

    if (existingAdmin) {
        console.log('Administrator account already exists. No changes made.');
        return;
    }

    const passwordHash = await bcrypt.hash(password, 12);

    await users.insertOne({
        username,
        firstName: '',
        lastName: '',
        passwordHash,
        role: 'admin',
        isActive: true,
        mustChangePassword: false,
        createdAt: new Date(),
        updatedAt: new Date()
    });

    console.log('Initial administrator account created successfully.');
}

createAdmin()
    .catch(error => {
        console.error('Administrator initialization failed:', error.message);
        process.exitCode = 1;
    })
    .finally(async () => {
        await closeDatabase();
    });
