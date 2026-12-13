
/*
 * authMiddleware.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 6, 2026
 * Version: 1.0
 *
 * Description: Verifies JWT authentication tokens and checks current
 * MongoDB account status before allowing access to protected API routes.
 */

const jwt = require('jsonwebtoken');
const userModel = require('../models/userModel');

// Verify the authentication token and retrieve the current account
async function authenticateToken(req, res, next) {
    try {
        const authHeader = req.headers.authorization;

        if (!authHeader || !authHeader.startsWith('Bearer ')) {
            return res.status(401).json({
                error: 'Authentication token is required'
            });
        }

        const token = authHeader.split(' ')[1];

        if (!token) {
            return res.status(401).json({
                error: 'Authentication token is required'
            });
        }

        const decoded = jwt.verify(token, process.env.JWT_SECRET);

        const user = await userModel.getUserById(decoded.sub);

        if (!user || !user.isActive) {
            return res.status(401).json({
                error: 'Account is invalid or disabled'
            });
        }

        // Attach current account information to the request
        req.user = {
            id: user._id.toString(),
            username: user.username,
            firstName: user.firstName,
            lastName: user.lastName,
            role: user.role
        };

        next();

    } catch (error) {
        if (
            error.name === 'JsonWebTokenError' ||
            error.name === 'TokenExpiredError' ||
            error.name === 'NotBeforeError'
        ) {
            return res.status(401).json({
                error: 'Invalid or expired authentication token'
            });
        }

        console.error('Authentication middleware error:', error);

        return res.status(500).json({
            error: 'Authentication verification failed'
        });
    }
}

module.exports = {
    authenticateToken
};
