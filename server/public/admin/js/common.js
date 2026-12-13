/*
 * common.js
 * Danny Newkirk
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Shared functionality for the
 * web administration interface.
 */

// Clear the current administrator session.
function logout() {
    sessionStorage.removeItem('adminToken');
    window.location.replace('/admin/login');
}

// Verify administrator access and initialize the current page.
async function verifyAdminSession(onVerified) {
    const token = sessionStorage.getItem('adminToken');

    if (!token) {
        logout();
        return;
    }

    try {
        const response = await authenticatedFetch('/api/admin/session');

        if (!response) return;

        if (!response.ok) {
            throw new Error('Invalid administrator session');
        }

        const data = await response.json();
        const user = data.user;
        const displayName = user.firstName?.trim() || user.username;

        document.getElementById('welcomeMessage').textContent =
            `Welcome, ${displayName}`;

        document.getElementById('dashboardContent').hidden = false;

        if (onVerified) {
            await onVerified(user);
        }

    } catch (error) {
        logout();
    }
}

// Configure the shared logout button.
document.getElementById('logoutButton')
    .addEventListener('click', logout);
// Create and populate a table cell.
function appendCell(row, value) {
    const cell = document.createElement('td');

    cell.textContent = value;
    row.appendChild(cell);

    return cell;
}

// Display a temporary success notification.
function showSuccessMessage(message) {
    document.getElementById('successToast')?.remove();

    const toast = document.createElement('div');

    toast.id = 'successToast';
    toast.className = 'success-toast';
    toast.setAttribute('role', 'status');
    toast.textContent = message;

    document.body.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 4000);
}

// Send an authenticated request to the API.
async function authenticatedFetch(url, options = {}, logoutOnForbidden = true) {
    const token = sessionStorage.getItem('adminToken');
    const headers = new Headers(options.headers);

    headers.set('Authorization', `Bearer ${token}`);

    if (options.body) {
        headers.set('Content-Type', 'application/json');
    }

    const response = await fetch(url, {
        cache: 'no-store',
        ...options,
        headers
    });

    if (response.status === 401 ||
        (logoutOnForbidden && response.status === 403)) {
        logout();
        return null;
    }

    return response;
}