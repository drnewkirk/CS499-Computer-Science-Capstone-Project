const express = require('express');
const dotenv = require('dotenv');
const { connectToDatabase } = require('./config/database');
const inventoryRoutes = require('./routes/inventory');
const authRoutes = require('./routes/auth');
const adminRoutes = require('./routes/admin');
const adminPages = require('./routes/adminPages');
const { getJwtSecret } = require('./config/jwtSecret');
const path = require('path');
const { engine } = require('express-handlebars');


dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

// Configure the Handlebars template engine.
app.engine('hbs', engine({
    extname: '.hbs',
    defaultLayout: 'main',
    layoutsDir: path.join(__dirname, '../views/layouts'),
    partialsDir: path.join(__dirname, '../views/partials')
}));

app.set('view engine', 'hbs');
app.set('views', path.join(__dirname, '../views'));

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

// Render administration page templates.
app.use('/admin', adminPages);

//routes used
// Serve the web-based administration interface.
app.use('/admin', express.static(
    path.join(__dirname, '../public/admin')
));
app.use('/api/inventory', inventoryRoutes);
app.use('/api/auth', authRoutes);
app.use('/api/admin', adminRoutes);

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
