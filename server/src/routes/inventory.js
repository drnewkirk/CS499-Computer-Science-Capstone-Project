/*
 * inventory.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 6, 2026
 * Description: Defines authenticated API routes for inventory
 * operations and restricts inventory deletion to administrators.
 */

const express = require('express');
const router = express.Router();

const inventoryController = require('../controllers/inventoryController');
const { authenticateToken } = require('../middleware/authMiddleware');

// Require authentication for all inventory routes.
router.use(authenticateToken);

router.get('/', inventoryController.getAllItems);
router.get('/:id', inventoryController.getItemById);
router.post('/', inventoryController.createItem);
router.put('/:id', inventoryController.updateItem);
router.patch('/:id/quantity', inventoryController.adjustQuantity);

// Only administrators can delete inventory.
router.delete('/:id', (req, res, next) => {
    if (req.user.role !== 'admin') {
        return res.status(403).json({ error: 'Administrator access required' });
    }

    next();
}, inventoryController.deleteItem);

module.exports = router;

























