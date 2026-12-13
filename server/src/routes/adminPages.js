/*
 * adminPages.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 13, 2026
 * Version: 1.0
 */

const express = require('express');

const router = express.Router();

// Render the administrator login page.
router.get('/login', (req, res) => {
    res.render('login', {
        layout: 'login',
        title: 'Administrator Login'
    });
});

// Render the administration dashboard.
router.get('/', (req, res) => {
    res.render('dashboard', {
        title: 'Dashboard',
        activeDashboard: true,
        pageScript: 'dashboard.js'
    });
});

// Render the user management page.
router.get('/users', (req, res) => {
    res.render('users', {
        title: 'User Management',
        activeUsers: true,
        pageScript: 'users.js'
    });
});

// Render the inventory management page.
router.get('/inventory', (req, res) => {
    res.render('inventory', {
        title: 'Inventory Management',
        activeInventory: true,
        pageScript: 'inventory.js'
    });
});

module.exports = router;