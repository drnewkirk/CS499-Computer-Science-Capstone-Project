/*
 * adminMiddleware.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Restricts administrative endpoints
 * to authenticated users with administrator privileges.
 */

// Verify that the authenticated user is an administrator.
function requireAdmin(req, res, next) {
    if (!req.user) {
        return res.status(401).json({
            error: 'Authentication is required'
        });
    }

    if (req.user.role !== 'admin') {
        return res.status(403).json({
            error: 'Administrator privileges are required'
        });
    }

    next();
}

module.exports = {
    requireAdmin
};