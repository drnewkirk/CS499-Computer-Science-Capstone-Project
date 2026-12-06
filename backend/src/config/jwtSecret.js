/*
 * jwtSecret.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: November 27, 2026
 *
 * Description: Generates and securely stores the JWT signing secret,
 * reusing the persisted secret across API container restarts.
 */

const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

const SECRET_FILE = process.env.JWT_SECRET_FILE || '/data/jwt_secret';

// Retrieve the existing secret or generate a new one.
function getJwtSecret() {
    const directory = path.dirname(SECRET_FILE);

    fs.mkdirSync(directory, {
        recursive: true,
        mode: 0o700
    });

    try {
        const secret = fs.readFileSync(SECRET_FILE, 'utf8').trim();

        if (secret.length < 64) {
            throw new Error('Stored JWT secret is invalid or incomplete');
        }

        return secret;
    } catch (error) {
        if (error.code !== 'ENOENT') {
            throw error;
        }
    }

    const secret = crypto.randomBytes(64).toString('hex');

    try {
        const file = fs.openSync(SECRET_FILE, 'wx', 0o600);

        try {
            fs.writeFileSync(file, secret, 'utf8');
            fs.fsyncSync(file);
        } finally {
            fs.closeSync(file);
        }

        return secret;
    } catch (error) {
        // Another process may have created the secret first.
        if (error.code === 'EEXIST') {
            const existingSecret = fs.readFileSync(
                SECRET_FILE,
                'utf8'
            ).trim();

            if (existingSecret.length < 64) {
                throw new Error('Stored JWT secret is invalid');
            }

            return existingSecret;
        }

        throw error;
    }
}

module.exports = {
    getJwtSecret
};
