const {
    getDatabase,
    synchronizeInventoryCounter
} = require('../config/database');

const COLLECTION = 'inventory';

// Retrieve all inventory items
async function getAllItems() {
    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    return await collection.find({}).toArray();
}

// Retrieve an inventory item by its integer ID
async function getItemById(id) {
    const numericId = Number(id);

    if (!Number.isInteger(numericId)) {
        throw new Error('Invalid inventory item ID');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    return await collection.findOne({ id: numericId });
}

// Atomically generates the next sequential inventory ID.
async function getNextInventoryId() {
    const db = getDatabase();
    const counters = db.collection('counters');

    const counter = await counters.findOneAndUpdate(
        { _id: 'inventoryId' },
        { $inc: { sequence: 1 } },
        {
            upsert: true,
            returnDocument: 'after'
        }
    );

    return counter.sequence;
}

// Create a new inventory item.
async function createItem(itemData) {
    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const newItem = {
        id: await getNextInventoryId(),
        name: itemData.name.trim(),
        quantity: itemData.quantity,
        date: itemData.date || new Date().toISOString(),
        description: itemData.description || ''
    };

    try {
        await collection.insertOne(newItem);
    } catch (error) {

        // Recover only from duplicate inventory IDs.
        if (error.code !== 11000 || error.keyPattern?.id !== 1) {
            throw error;
        }

        console.warn('Duplicate inventory ID detected. Synchronizing counter.');

        await synchronizeInventoryCounter();

        // Generate a new ID and retry the insertion once.
        newItem.id = await getNextInventoryId();

        await collection.insertOne(newItem);
    }

    return newItem;
}

// Update an existing inventory item
async function updateItem(id, itemData) {
    const numericId = Number(id);

    if (!Number.isInteger(numericId)) {
        throw new Error('Invalid inventory item ID');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const updatedItem = await collection.findOneAndUpdate(
        { id: numericId },
        {
            $set: {
                name: itemData.name.trim(),
                quantity: itemData.quantity,
                date: itemData.date,
                description: itemData.description
            }
        },
        { returnDocument: 'after' }
    );

    return updatedItem;
}


async function deleteItem(id) {
    const numericId = Number(id);

    if (!Number.isInteger(numericId)) {
        throw new Error('Invalid inventory item ID');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const result = await collection.deleteOne({
        id: numericId
    });

    return result.deletedCount > 0;
}

// Atomically adjusts inventory quantity in MongoDB
async function adjustQuantity(id, adjustment) {
    const numericId = Number(id);

    if (!Number.isInteger(numericId)) {
        throw new Error('Invalid inventory item ID');
    }

    if (!Number.isInteger(adjustment) || adjustment === 0) {
        throw new Error('Adjustment must be a non-zero integer');
    }

    const db = getDatabase();
    const collection = db.collection(COLLECTION);

    const filter = { id: numericId };

    // Prevent stock from dropping below zero.
    if (adjustment < 0) {
        filter.quantity = { $gte: Math.abs(adjustment) };
    }

    const updatedItem = await collection.findOneAndUpdate(
        filter,
        { $inc: { quantity: adjustment } },
        { returnDocument: 'after' }
    );

    return updatedItem;
}

///CRUD Exports
module.exports = {
    getAllItems,
    getItemById,
    createItem,
    updateItem,
    adjustQuantity,
    deleteItem
};
