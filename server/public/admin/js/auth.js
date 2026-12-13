/*
 * auth.js
 * Danny Newkirk
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Handles administrator login and
 * browser session authentication.
 */

const loginForm = document.getElementById('loginForm');
const loginButton = document.getElementById('loginButton');
const loginError = document.getElementById('loginError');

// Handle administrator login.
loginForm.addEventListener('submit', async (event) => {
    event.preventDefault();

    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    loginError.textContent = '';
    loginButton.disabled = true;
    loginButton.textContent = 'Signing in...';

    // Remove any previous session.
    sessionStorage.removeItem('adminToken');

    try {
        // Authenticate using the existing API.
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                username,
                password
            })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || 'Login failed');
        }

        // Verify administrator privileges.
        const sessionResponse = await fetch('/api/admin/session', {
            headers: {
                'Authorization': `Bearer ${data.token}`
            },
            cache: 'no-store'
        });

        if (sessionResponse.status === 403) {
            throw new Error('Administrator privileges are required');
        }

        if (!sessionResponse.ok) {
            throw new Error('Unable to verify administrator session');
        }

        // Store the token for the current browser session.
        sessionStorage.setItem('adminToken', data.token);

        // Redirect to the dashboard.
        window.location.replace('/admin/');

    } catch (error) {
        loginError.textContent = error.message;

    } finally {
        document.getElementById('password').value = '';
        loginButton.disabled = false;
        loginButton.textContent = 'Login';
    }
});

// Enable login after the event handler is registered.
loginButton.disabled = false;