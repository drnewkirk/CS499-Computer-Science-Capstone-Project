/*
 * admin.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Defines protected administrative API routes.
 */

const express = require('express');
const router = express.Router();

const { authenticateToken } = require('../middleware/authMiddleware');
const { requireAdmin } = require('../middleware/adminMiddleware');
const adminController = require('../controllers/adminController');

// Require administrator authorization for all routes.
router.use(authenticateToken);
router.use(requireAdmin);

// Verify administrator access.
router.get('/session', (req, res) => {
    res.status(200).json({
        message: 'Administrator access granted',
        user: req.user
    });
});

//CRUD Routing
// Retrieve administration dashboard statistics.
router.get('/stats', adminController.getStats);
// Retrieve registered user accounts.
router.get('/users', adminController.getUsers);
// Create a new user account.
router.post('/users', adminController.createUser);
// Permanently delete a user account.
router.delete('/users/:id', adminController.deleteUser);
// Update an existing user account.
router.put('/users/:id', adminController.updateUser);
// Reset an existing user's password.
router.patch('/users/:id/password', adminController.resetPassword);

module.exports = router;