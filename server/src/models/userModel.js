/*
 * userModel.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 4, 2026

 *
 * Description: Manages MongoDB user accounts, including account
 * creation, username retrieval, password hashing, and verification.
 */

const { getDatabase } = require('../config/database');
const bcrypt = require('bcryptjs');

const COLLECTION = 'users';
const SALT_ROUNDS = 12;

// Create the unique username index
async function ensureUserIndexes() {
    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    await collection.createIndex(
        { username: 1 },
        { unique: true }
    );
}

// Retrieve a user by username
async function getUserByUsername(username) {
    if (!username || typeof username !== 'string') {
        throw new Error('A valid username is required');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    return await collection.findOne({
        username: username.trim()
    });
}

// Retrieve a user by MongoDB ID
async function getUserById(id) {
    const { ObjectId } = require('mongodb');

    if (!ObjectId.isValid(id)) {
        return null;
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    return await collection.findOne({
        _id: new ObjectId(id)
    });
}

// Create a new user with a hashed password
async function createUser(userData) {
    if (!userData.username || !userData.password) {
        throw new Error('Username and password are required');
    }

    const username = userData.username.trim();

    if (!username) {
        throw new Error('Username cannot be empty');
    }

    if (!['user', 'admin'].includes(userData.role)) {
        throw new Error('Invalid user role');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const passwordHash = await bcrypt.hash(
        userData.password,
        SALT_ROUNDS
    );

    const newUser = {
        username,
        firstName: userData.firstName || '',
        lastName: userData.lastName || '',
        passwordHash,
        role: userData.role,
        isActive: true,
        mustChangePassword: false,
        createdAt: new Date(),
        updatedAt: new Date()
    };

    const result = await collection.insertOne(newUser);

    return {
        id: result.insertedId,
        username: newUser.username,
        firstName: newUser.firstName,
        lastName: newUser.lastName,
        role: newUser.role,
        isActive: newUser.isActive
    };
}

// Verify a submitted password against its stored hash
async function verifyPassword(password, passwordHash) {
    if (!password || !passwordHash) {
        return false;
    }

    return await bcrypt.compare(password, passwordHash);
}

// Retrieve registered users without sensitive account information.
async function getAllUsers() {
    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const users = await collection.find(
        {},
        {
            projection: {
                _id: 1,
                username: 1,
                firstName: 1,
                lastName: 1,
                role: 1,
                isActive: 1,
                createdAt: 1
            }
        }
    ).sort({ username: 1 }).toArray();

    return users.map(user => ({
        id: user._id.toString(),
        username: user.username,
        firstName: user.firstName,
        lastName: user.lastName,
        role: user.role,
        isActive: user.isActive,
        createdAt: user.createdAt
    }));
}

// Permanently delete a user account by MongoDB ID.
async function deleteUser(id) {
    const { ObjectId } = require('mongodb');

    if (!ObjectId.isValid(id)) {
        return false;
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const result = await collection.deleteOne({
        _id: new ObjectId(id)
    });

    return result.deletedCount === 1;
}
// Update an existing user's account information.
async function updateUser(id, userData) {
    const { ObjectId } = require('mongodb');

    if (!ObjectId.isValid(id)) {
        return false;
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const result = await collection.updateOne(
        { _id: new ObjectId(id) },
        {
            $set: {
                username: userData.username.trim(),
                firstName: userData.firstName.trim(),
                lastName: userData.lastName.trim(),
                role: userData.role,
                updatedAt: new Date()
            }
        }
    );

    return result.matchedCount === 1;
}

// Reset an existing user's password.
async function resetPassword(id, password) {
    const { ObjectId } = require('mongodb');

    if (!ObjectId.isValid(id)) {
        return false;
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    // Hash the new password before storing it.
    const passwordHash = await bcrypt.hash(
        password,
        SALT_ROUNDS
    );

    const result = await collection.updateOne(
        { _id: new ObjectId(id) },
        {
            $set: {
                passwordHash,
                updatedAt: new Date()
            }
        }
    );

    return result.matchedCount === 1;
}

// Export user model functions
module.exports = {
    ensureUserIndexes,
    getUserByUsername,
    getUserById,
    createUser,
    verifyPassword,
    getAllUsers,
    deleteUser,
    updateUser,
    resetPassword
};
