/*
 * adminController.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Handles administrative API requests.
 */

const { getDatabase } = require('../config/database');
const userModel = require('../models/userModel');
const { ObjectId } = require('mongodb');

// Retrieve dashboard statistics.
async function getStats(req, res) {
    try {
        const db = getDatabase();

        const inventory = db.collection('inventory');
        const users = db.collection('users');

        // Retrieve database counts concurrently.
        const [inventoryCount, userCount, activeUserCount] =
            await Promise.all([
                inventory.countDocuments({}),
                users.countDocuments({}),
                users.countDocuments({ isActive: true })
            ]);

        res.status(200).json({
            inventoryCount,
            userCount,
            activeUserCount,
            serverStatus: 'Online'
        });

    } catch (error) {
        console.error('Error retrieving dashboard statistics:', error);

        res.status(500).json({
            error: 'Unable to retrieve dashboard statistics'
        });
    }
}

// Retrieve all registered user accounts.
async function getUsers(req, res) {
    try {
        const users = await userModel.getAllUsers();

        res.status(200).json(users);

    } catch (error) {
        console.error('Error retrieving users:', error);

        res.status(500).json({
            error: 'Unable to retrieve user accounts'
        });
    }
}

// Create a new user account.
async function createUser(req, res) {
    try {
        const {
            username,
            password,
            firstName = '',
            lastName = '',
            role = 'user'
        } = req.body || {};

        // Validate the username.
        if (
            typeof username !== 'string' ||
            username.trim().length < 3 ||
            username.trim().length > 50
        ) {
            return res.status(400).json({
                error: 'Username must contain between 3 and 50 characters'
            });
        }

        // Validate the password.
        if (
            typeof password !== 'string' ||
            password.length < 8 ||
            Buffer.byteLength(password, 'utf8') > 72
        ) {
            return res.status(400).json({
                error: 'Password must contain at least 8 characters and not exceed 72 bytes'
            });
        }

        // Validate the user's name.
        if (
            typeof firstName !== 'string' ||
            typeof lastName !== 'string' ||
            firstName.length > 50 ||
            lastName.length > 50
        ) {
            return res.status(400).json({
                error: 'Invalid first or last name'
            });
        }

        // Validate the requested role.
        if (!['user', 'admin'].includes(role)) {
            return res.status(400).json({
                error: 'Invalid user role'
            });
        }

        // Create the account using the existing user model.
        const user = await userModel.createUser({
            username: username.trim(),
            password,
            firstName: firstName.trim(),
            lastName: lastName.trim(),
            role
        });

        res.status(201).json(user);

    } catch (error) {

        // Handle duplicate usernames.
        if (error.code === 11000) {
            return res.status(409).json({
                error: 'Username already exists'
            });
        }

        console.error('Error creating user:', error);

        res.status(500).json({
            error: 'Unable to create user account'
        });
    }
}

// Permanently delete a registered user account.
async function deleteUser(req, res) {
    try {
        const { id } = req.params;

        // Validate the supplied user ID.
        if (!ObjectId.isValid(id)) {
            return res.status(400).json({
                error: 'Invalid user ID'
            });
        }

        // Prevent administrators from deleting their own accounts.
        if (new ObjectId(id).equals(req.user.id)) {
            return res.status(403).json({
                error: 'You cannot delete your own account'
            });
        }

        // Delete the requested user.
        const deleted = await userModel.deleteUser(id);

        if (!deleted) {
            return res.status(404).json({
                error: 'User account not found'
            });
        }

        res.status(200).json({
            message: 'User account deleted successfully'
        });

    } catch (error) {
        console.error('Error deleting user:', error);

        res.status(500).json({
            error: 'Unable to delete user account'
        });
    }
}
// Update an existing user account.
async function updateUser(req, res) {
    try {
        const { id } = req.params;

        const {
            username,
            firstName = '',
            lastName = '',
            role
        } = req.body || {};

        // Validate the supplied user ID.
        if (!ObjectId.isValid(id)) {
            return res.status(400).json({
                error: 'Invalid user ID'
            });
        }

        // Validate the username.
        if (
            typeof username !== 'string' ||
            username.trim().length < 3 ||
            username.trim().length > 50
        ) {
            return res.status(400).json({
                error: 'Username must contain between 3 and 50 characters'
            });
        }

        // Validate the user's name.
        if (
            typeof firstName !== 'string' ||
            typeof lastName !== 'string' ||
            firstName.length > 50 ||
            lastName.length > 50
        ) {
            return res.status(400).json({
                error: 'Invalid first or last name'
            });
        }

        // Validate the requested role.
        if (!['user', 'admin'].includes(role)) {
            return res.status(400).json({
                error: 'Invalid user role'
            });
        }

        // Prevent administrators from removing their own privileges.
        if (
            new ObjectId(id).equals(req.user.id) &&
            role !== 'admin'
        ) {
            return res.status(403).json({
                error: 'You cannot remove your own administrator privileges'
            });
        }

        // Update the account.
        const updated = await userModel.updateUser(id, {
            username,
            firstName,
            lastName,
            role
        });

        if (!updated) {
            return res.status(404).json({
                error: 'User account not found'
            });
        }

        res.status(200).json({
            message: 'User account updated successfully'
        });

    } catch (error) {

        // Handle duplicate usernames.
        if (error.code === 11000) {
            return res.status(409).json({
                error: 'Username already exists'
            });
        }

        console.error('Error updating user:', error);

        res.status(500).json({
            error: 'Unable to update user account'
        });
    }
}

// Reset an existing user's password.
async function resetPassword(req, res) {
    try {
        const { id } = req.params;
        const { password } = req.body || {};

        // Validate the supplied user ID.
        if (!ObjectId.isValid(id)) {
            return res.status(400).json({
                error: 'Invalid user ID'
            });
        }

        // Validate the new password.
        if (
            typeof password !== 'string' ||
            password.length < 8 ||
            Buffer.byteLength(password, 'utf8') > 72
        ) {
            return res.status(400).json({
                error: 'Password must contain at least 8 characters and not exceed 72 bytes'
            });
        }

        // Reset the user's password.
        const updated = await userModel.resetPassword(
            id,
            password
        );

        if (!updated) {
            return res.status(404).json({
                error: 'User account not found'
            });
        }

        res.status(200).json({
            message: 'Password reset successfully'
        });

    } catch (error) {
        console.error('Error resetting password:', error);

        res.status(500).json({
            error: 'Unable to reset password'
        });
    }
}

module.exports = {
    getStats,
    getUsers,
    createUser,
    deleteUser,
    updateUser,
    resetPassword
};