const { MongoClient } = require('mongodb');

let client;
let database;

async function connectToDatabase() {
    const uri = process.env.MONGO_URI;

    client = new MongoClient(uri);
    await client.connect();

    database = client.db();

    console.log('Connected to MongoDB');

    return database;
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
    closeDatabase
};













































































