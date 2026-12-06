/*
 * authController.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 4, 2026
 *
 * Description: Handles user authentication by verifying account credentials,
 * checking account status, and issuing JWT authentication tokens.
 */

const jwt = require('jsonwebtoken');
const userModel = require('../models/userModel');

// POST /api/auth/login
async function login(req, res) {
    try {
        const { username, password } = req.body;

        // Validate login credentials
        if (
            typeof username !== 'string' ||
            !username.trim() ||
            typeof password !== 'string' ||
            !password
        ) {
            return res.status(400).json({
                error: 'Username and password are required'
            });
        }

        // Retrieve the account
        const user = await userModel.getUserByUsername(username);

        // Reject missing or disabled accounts
        if (!user || !user.isActive) {
            return res.status(401).json({
                error: 'Invalid username or password'
            });
        }

        // Verify the submitted password
        const passwordValid = await userModel.verifyPassword(
            password,
            user.passwordHash
        );

        if (!passwordValid) {
            return res.status(401).json({
                error: 'Invalid username or password'
            });
        }

        // Generate an authentication token
        const token = jwt.sign(
            {
                username: user.username,
                role: user.role
            },
            process.env.JWT_SECRET,
            {
                subject: user._id.toString(),
                expiresIn: '8h'
            }
        );

        // Return the token and basic account information
        res.status(200).json({
            message: 'Login successful',
            token,
            user: {
                id: user._id,
                username: user.username,
                firstName: user.firstName,
                lastName: user.lastName,
                role: user.role,
                mustChangePassword: user.mustChangePassword
            }
        });

    } catch (error) {
        console.error('Authentication error:', error);

        res.status(500).json({
            error: 'Authentication failed'
        });
    }
}

module.exports = {
    login
};
