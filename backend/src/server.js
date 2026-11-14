const express = require('express');
const dotenv = require('dotenv');
const { connectToDatabase } = require('./config/database');
const inventoryRoutes = require('./routes/inventory');


dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());
app.use('/api/inventory', inventoryRoutes);

app.get('/api/health', (req, res) => {
    res.status(200).json({
        status: 'OK',
        message: 'Warehouse Inventory API is running'
    });
});

async function startServer() {
    try {
        await connectToDatabase();

        app.listen(PORT, '0.0.0.0', () => {
            console.log(`API listening on port ${PORT}`);
        });
    } catch (error) {
        console.error('Failed to start API:', error);
        process.exit(1);
    }
}

startServer();