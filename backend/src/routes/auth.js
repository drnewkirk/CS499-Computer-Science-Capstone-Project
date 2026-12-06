/*
 * auth.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 6, 2026
 *
 * Description: Defines API routes for user authentication and
 * connects login requests to the authentication controller.
 */

const express = require('express');
const router = express.Router();

const authController = require('../controllers/authController');

// POST /api/auth/login
router.post('/login', authController.login);

module.exports = router;
