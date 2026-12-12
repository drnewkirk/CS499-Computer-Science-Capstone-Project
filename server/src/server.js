const express = require('express');
const dotenv = require('dotenv');
const { connectToDatabase } = require('./config/database');
const inventoryRoutes = require('./routes/inventory');
const authRoutes = require('./routes/auth');
const { getJwtSecret } = require('./config/jwtSecret');


dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

// Log incoming API requests and their response status.
app.use((req, res, next) => {
    const start = Date.now();

    res.on('finish', () => {
        console.log(
            `${new Date().toISOString()} ${req.method} ${req.originalUrl} ${res.statusCode} ${Date.now() - start}ms`
        );
    });

    next();
});

app.use('/api/inventory', inventoryRoutes);
app.use('/api/auth', authRoutes);

app.get('/api/health', (req, res) => {
    res.status(200).json({
        status: 'OK',
        message: 'Warehouse Inventory API is running'
    });
});

async function startServer() {
    try {
        await connectToDatabase();
        process.env.JWT_SECRET = getJwtSecret();

        app.listen(PORT, '0.0.0.0', () => {
            console.log(`API listening on port ${PORT}`);
        });
    } catch (error) {
        console.error('Failed to start API:', error);
        process.exit(1);
    }
}

startServer();
