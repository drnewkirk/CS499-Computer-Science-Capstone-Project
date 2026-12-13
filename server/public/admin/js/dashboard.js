/*
 * dashboard.js
 * Danny Newkirk
 * Date: December 13, 2026
 * Version: 1.4
 *
 * Description: Retrieves and displays
 * administration dashboard statistics.
 */

// Retrieve and display dashboard statistics.
async function loadStats() {
    try {
        const response = await authenticatedFetch('/api/admin/stats');

        if (!response) return;

        if (!response.ok) {
            throw new Error('Unable to retrieve statistics');
        }

        const data = await response.json();

        document.getElementById('inventoryCount').textContent =
            data.inventoryCount.toLocaleString();

        document.getElementById('userCount').textContent =
            data.userCount.toLocaleString();

        document.getElementById('activeUserCount').textContent =
            data.activeUserCount.toLocaleString();

        const serverStatus = document.getElementById('serverStatus');

        serverStatus.textContent = data.serverStatus;
        serverStatus.className = 'status-online';

    } catch (error) {
        console.error(error);

        const serverStatus = document.getElementById('serverStatus');

        serverStatus.textContent = 'Unavailable';
        serverStatus.className = 'status-offline';
    }
}

// Initialize the dashboard.
verifyAdminSession(loadStats);