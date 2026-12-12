const inventoryModel = require('../models/inventoryModel');

// GET /api/inventory
async function getAllItems(req, res) {
    try {
        const items = await inventoryModel.getAllItems();

        res.status(200).json(items);
    } catch (error) {
        console.error('Error retrieving inventory:', error);

        res.status(500).json({
            error: 'Failed to retrieve inventory'
        });
    }
}

// GET /api/inventory/:id
async function getItemById(req, res) {
    try {
        const item = await inventoryModel.getItemById(req.params.id);

        if (!item) {
            return res.status(404).json({
                error: 'Inventory item not found'
            });
        }

        res.status(200).json(item);
    } catch (error) {
        console.error('Error retrieving inventory item:', error);

        if (error.message === 'Invalid inventory item ID') {
            return res.status(400).json({
                error: error.message
            });
        }

        res.status(500).json({
            error: 'Failed to retrieve inventory item'
        });
    }
}


async function createItem(req, res) {
    try {
        const { name, quantity, date, description } = req.body;

        // Validate required fields
        if (typeof name !== 'string' || !name.trim()) {
            return res.status(400).json({
                error: 'Item name is required'
            });
        }

        if (!Number.isInteger(quantity) || quantity < 0) {
            return res.status(400).json({
                error: 'Quantity must be a non-negative integer'
            });
        }

        if (date !== undefined &&
            (typeof date !== 'string' || !date.trim())) {
            return res.status(400).json({
                error: 'Date must be a non-empty string'
            });
        }

        if (description !== undefined &&
            typeof description !== 'string') {
            return res.status(400).json({
                error: 'Description must be a string'
            });
        }

        const newItem = await inventoryModel.createItem({
            name,
            quantity,
            date,
            description
        });

        res.status(201).json(newItem);

    } catch (error) {
        console.error('Error creating inventory item:', error);

        res.status(500).json({
            error: 'Failed to create inventory item'
        });
    }
}

// PUT /api/inventory/:id
async function updateItem(req, res) {
    try {
        const { name, quantity, date, description } = req.body;

        // Validate ID
        if (!Number.isInteger(Number(req.params.id))) {
            return res.status(400).json({
                error: 'Invalid inventory item ID'
            });
        }

        // Validate required fields
        if (typeof name !== 'string' || !name.trim()) {
            return res.status(400).json({
                error: 'Item name is required'
            });
        }

        if (!Number.isInteger(quantity) || quantity < 0) {
            return res.status(400).json({
                error: 'Quantity must be a non-negative integer'
            });
        }

        if (typeof date !== 'string' || !date.trim()) {
            return res.status(400).json({
                error: 'A valid date is required'
            });
        }

        if (typeof description !== 'string') {
            return res.status(400).json({
                error: 'Description must be a string'
            });
        }

        const updatedItem = await inventoryModel.updateItem(
            req.params.id,
            { name, quantity, date, description }
        );

        if (!updatedItem) {
            return res.status(404).json({
                error: 'Inventory item not found'
            });
        }

        res.status(200).json(updatedItem);

    } catch (error) {
        console.error('Error updating inventory item:', error);

        res.status(500).json({
            error: 'Failed to update inventory item'
        });
    }
}


async function deleteItem(req, res) {
    try {
        const id = Number(req.params.id);

        if (!Number.isInteger(id)) {
            return res.status(400).json({
                error: 'Invalid inventory item ID'
            });
        }

        const deleted = await inventoryModel.deleteItem(id);

        if (!deleted) {
            return res.status(404).json({
                error: 'Inventory item not found'
            });
        }

        res.status(200).json({
            message: 'Inventory item deleted successfully',
            id
        });

    } catch (error) {
        console.error('Error deleting inventory item:', error);

        res.status(500).json({
            error: 'Failed to delete inventory item'
        });
    }
}

// PATCH /api/inventory/:id/quantity
async function adjustQuantity(req, res) {
    try {
        const id = Number(req.params.id);
        const { adjustment } = req.body;

        if (!Number.isInteger(id)) {
            return res.status(400).json({
                error: 'Invalid inventory item ID'
            });
        }

        if (!Number.isInteger(adjustment) || adjustment === 0) {
            return res.status(400).json({
                error: 'Adjustment must be a non-zero integer'
            });
        }

        const updatedItem = await inventoryModel.adjustQuantity(
            id,
            adjustment
        );

        if (!updatedItem) {
            return res.status(409).json({
                error: 'Quantity adjustment could not be applied. Item may not exist or stock is insufficient.'
            });
        }

        res.status(200).json(updatedItem);

    } catch (error) {
        console.error('Error adjusting inventory quantity:', error);

        res.status(500).json({
            error: 'Failed to adjust inventory quantity'
        });
    }
}

module.exports = {
    getAllItems,
    getItemById,
    createItem,
    updateItem,
    adjustQuantity,
    deleteItem
};






































































































































































































































































































































































































































































































































































































































































































































