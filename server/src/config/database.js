const { MongoClient } = require('mongodb');

let client;
let database;

async function connectToDatabase() {
    const uri = process.env.MONGO_URI;

    client = new MongoClient(uri);
    await client.connect();

    database = client.db();

    console.log('Connected to MongoDB');

    // Synchronize the inventory counter before returning.
    await synchronizeInventoryCounter();

    return database;
}

// Synchronizes the inventory ID counter with existing records.
async function synchronizeInventoryCounter() {
    const db = getDatabase();

    const inventory = db.collection('inventory');
    const counters = db.collection('counters');

    // Retrieve the highest existing inventory ID.
    const highestItem = await inventory.findOne(
        {},
        {
            sort: { id: -1 },
            projection: { _id: 0, id: 1 }
        }
    );

    // Default to zero if the inventory collection is empty.
    const highestId = highestItem ? highestItem.id : 0;

    // Advance the counter without ever lowering its value.
    await counters.updateOne(
        { _id: 'inventoryId' },
        { $max: { sequence: highestId } },
        { upsert: true }
    );

    console.log('Inventory ID counter synchronized');
}

function getDatabase() {
    if (!database) {
        throw new Error('Database connection has not been established');
    }

    return database;
}

async function closeDatabase() {
    if (client) {
        await client.close();
        console.log('MongoDB connection closed');
    }
}

module.exports = {
    connectToDatabase,
    getDatabase,
    closeDatabase,
    synchronizeInventoryCounter
};













































































