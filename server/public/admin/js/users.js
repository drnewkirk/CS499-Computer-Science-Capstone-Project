/*
 * users.js
 * Danny Newkirk
 * Date: December 13, 2026
 * Version: 1.0
 *
 * Description: Handles the administration interface
 * for registered user accounts.
 */

let currentUserId = null;
let selectedUser = null;
let editingUser = null;
let resettingUser = null;

// Initialize user management.
async function verifySession() {
    await verifyAdminSession(async user => {
        currentUserId = user.id;
        await loadUsers();
    });
}

// Retrieve registered user accounts.
async function loadUsers() {
    const errorMessage = document.getElementById('usersError');

    errorMessage.textContent = '';

    try {
        const response = await authenticatedFetch('/api/admin/users');

        if (!response) return;

        if (!response.ok) {
            throw new Error('Unable to retrieve user accounts');
        }

        const users = await response.json();

        renderUsers(users);

    } catch (error) {
        errorMessage.textContent = error.message;
    }
}

// Populate the user management table.
function renderUsers(users) {
    const tableBody = document.getElementById('usersTableBody');

    tableBody.replaceChildren();

    users.forEach(user => {
        const row = document.createElement('tr');

        appendCell(row, user.username);
        appendCell(row, user.firstName || '-');
        appendCell(row, user.lastName || '-');
        appendCell(row, user.role);

        const statusCell = appendCell(
            row,
            user.isActive ? 'Active' : 'Disabled'
        );

        statusCell.className = user.isActive
            ? 'status-online'
            : 'status-offline';

        // Create the account actions cell.
        const actionsCell = document.createElement('td');

        const actions = document.createElement('div');
        actions.className = 'table-actions';

        // Create the Edit button.
        const editButton = document.createElement('button');

        editButton.textContent = 'Edit';
        editButton.className = 'edit-button';

        editButton.addEventListener('click', () => {
            openEditDialog(user);
        });

        actions.appendChild(editButton);

        // Create the Reset Password button.
        const resetButton = document.createElement('button');

        resetButton.textContent = 'Reset Password';
        resetButton.className = 'reset-button';

        resetButton.addEventListener('click', () => {
            openResetDialog(user);
        });

        actions.appendChild(resetButton);

        // Prevent administrators from deleting themselves.
        if (user.id !== currentUserId) {
            const deleteButton = document.createElement('button');

            deleteButton.textContent = 'Delete';
            deleteButton.className = 'delete-button';

            deleteButton.addEventListener('click', () => {
                openDeleteDialog(user);
            });

            actions.appendChild(deleteButton);
        } else {
            const currentUserLabel = document.createElement('span');

            currentUserLabel.textContent = 'Current user';
            currentUserLabel.className = 'current-user';

            actions.appendChild(currentUserLabel);
        }

        actionsCell.appendChild(actions);
        row.appendChild(actionsCell);

        tableBody.appendChild(row);
    });
}

// Combine the first and last name for display.
function formatFullName(user) {
    return `${user.firstName || ''} ${user.lastName || ''}`.trim();
}

// Add User dialog controls.
const addUserDialog = document.getElementById('addUserDialog');
const addUserForm = document.getElementById('addUserForm');
const addUserError = document.getElementById('addUserError');
const createUserButton = document.getElementById('createUserButton');
const cancelAddUser = document.getElementById('cancelAddUser');

// Open the Add User dialog.
document.getElementById('addUserButton')
    .addEventListener('click', () => {
        addUserForm.reset();
        addUserError.textContent = '';
        addUserDialog.showModal();
    });

// Clear form data whenever the dialog closes.
addUserDialog.addEventListener('close', () => {
    addUserForm.reset();
    addUserError.textContent = '';
});

// Prevent closing the dialog during account creation.
addUserDialog.addEventListener('cancel', event => {
    if (createUserButton.disabled) {
        event.preventDefault();
    }
});

// Handle new account creation.
addUserForm.addEventListener('submit', async event => {
    event.preventDefault();

    addUserError.textContent = '';

    const password = document.getElementById('newPassword').value;
    const confirmPassword = document.getElementById('confirmPassword').value;

    // Verify that both passwords match.
    if (password !== confirmPassword) {
        addUserError.textContent = 'Passwords do not match';
        return;
    }

    const userData = {
        username: document.getElementById('newUsername').value.trim(),
        firstName: document.getElementById('newFirstName').value.trim(),
        lastName: document.getElementById('newLastName').value.trim(),
        password,
        role: document.getElementById('newRole').value
    };

    createUserButton.disabled = true;
    cancelAddUser.disabled = true;
    createUserButton.textContent = 'Creating...';

    try {
        const response = await authenticatedFetch('/api/admin/users', {
            method: 'POST',
            body: JSON.stringify(userData)
        });

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || 'Unable to create user');
        }

        // Close the dialog and refresh the user table.
        addUserDialog.close();

        await loadUsers();

    } catch (error) {
        addUserError.textContent = error.message;

    } finally {
        createUserButton.disabled = false;
        cancelAddUser.disabled = false;
        createUserButton.textContent = 'Create User';
    }
});

// Delete User dialog controls.
const deleteUserDialog = document.getElementById('deleteUserDialog');
const deleteUserError = document.getElementById('deleteUserError');
const confirmDeleteUser = document.getElementById('confirmDeleteUser');
const cancelDeleteUser = document.getElementById('cancelDeleteUser');

// Open the confirmation dialog for the selected account.
function openDeleteDialog(user) {
    selectedUser = user;

    document.getElementById('deleteUsername').textContent =
        user.username;

    document.getElementById('deleteFullName').textContent =
        formatFullName(user);

    deleteUserError.textContent = '';

    deleteUserDialog.showModal();
}

// Clear the selected account when the dialog closes.
deleteUserDialog.addEventListener('close', () => {
    selectedUser = null;
    deleteUserError.textContent = '';
});

// Prevent closing the dialog during deletion.
deleteUserDialog.addEventListener('cancel', event => {
    if (confirmDeleteUser.disabled) {
        event.preventDefault();
    }
});

// Permanently delete the selected account.
confirmDeleteUser.addEventListener('click', async () => {

    if (!selectedUser || confirmDeleteUser.disabled) {
        return;
    }

    deleteUserError.textContent = '';

    confirmDeleteUser.disabled = true;
    cancelDeleteUser.disabled = true;
    confirmDeleteUser.textContent = 'Deleting...';

    try {
        const response = await authenticatedFetch(
            `/api/admin/users/${encodeURIComponent(selectedUser.id)}`,
            {
                method: 'DELETE'
            }
        );

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || 'Unable to delete user');
        }

        deleteUserDialog.close();

        // Refresh the user table.
        await loadUsers();

    } catch (error) {
        deleteUserError.textContent = error.message;

    } finally {
        confirmDeleteUser.disabled = false;
        cancelDeleteUser.disabled = false;
        confirmDeleteUser.textContent = 'Delete User';
    }
});

// Edit User dialog controls.
const editUserDialog = document.getElementById('editUserDialog');
const editUserForm = document.getElementById('editUserForm');
const editUserError = document.getElementById('editUserError');
const saveUserButton = document.getElementById('saveUserButton');
const cancelEditUser = document.getElementById('cancelEditUser');
const editRole = document.getElementById('editRole');

// Open the Edit User dialog.
function openEditDialog(user) {
    editingUser = user;

    // Populate existing account information.
    document.getElementById('editUsername').value =
        user.username;

    document.getElementById('editFirstName').value =
        user.firstName || '';

    document.getElementById('editLastName').value =
        user.lastName || '';

    editRole.value = user.role;

    // Prevent administrators from changing their own role.
    const isCurrentUser = user.id === currentUserId;

    editRole.disabled = isCurrentUser;

    document.getElementById('editRoleNote').hidden =
        !isCurrentUser;

    editUserError.textContent = '';

    editUserDialog.showModal();
}

// Clear the form when the dialog closes.
editUserDialog.addEventListener('close', () => {
    editingUser = null;
    editUserForm.reset();
    editUserError.textContent = '';
    editRole.disabled = false;
});

// Prevent closing the dialog while saving.
editUserDialog.addEventListener('cancel', event => {
    if (saveUserButton.disabled) {
        event.preventDefault();
    }
});

// Save updated account information.
editUserForm.addEventListener('submit', async event => {
    event.preventDefault();

    if (!editingUser || saveUserButton.disabled) {
        return;
    }

    editUserError.textContent = '';

    const userId = editingUser.id;

    const userData = {
        username: document.getElementById('editUsername').value.trim(),
        firstName: document.getElementById('editFirstName').value.trim(),
        lastName: document.getElementById('editLastName').value.trim(),
        role: editRole.value
    };

    saveUserButton.disabled = true;
    cancelEditUser.disabled = true;
    saveUserButton.textContent = 'Saving...';

    try {
        const response = await authenticatedFetch(
            `/api/admin/users/${encodeURIComponent(userId)}`,
            {
                method: 'PUT',
                body: JSON.stringify(userData)
            },
            false
        );

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || 'Unable to update user account'
            );
        }

        editUserDialog.close();

        // Refresh the session if editing the current account.
        if (userId === currentUserId) {
            await verifySession();
        } else {
            await loadUsers();
        }

    } catch (error) {
        editUserError.textContent = error.message;

    } finally {
        saveUserButton.disabled = false;
        cancelEditUser.disabled = false;
        saveUserButton.textContent = 'Save Changes';
    }
});

// Reset Password dialog controls.
const resetPasswordDialog =
    document.getElementById('resetPasswordDialog');

const resetPasswordForm =
    document.getElementById('resetPasswordForm');

const resetPasswordError =
    document.getElementById('resetPasswordError');

const resetPasswordButton =
    document.getElementById('resetPasswordButton');

const cancelResetPassword =
    document.getElementById('cancelResetPassword');

// Open the Reset Password dialog.
function openResetDialog(user) {
    resettingUser = user;

    resetPasswordForm.reset();
    resetPasswordError.textContent = '';

    document.getElementById('resetUsername').textContent =
        user.username;

    document.getElementById('resetFullName').textContent =
        formatFullName(user);

    resetPasswordDialog.showModal();
}

// Clear sensitive form data when the dialog closes.
resetPasswordDialog.addEventListener('close', () => {
    resettingUser = null;
    resetPasswordForm.reset();
    resetPasswordError.textContent = '';
});

// Prevent closing the dialog during a password reset.
resetPasswordDialog.addEventListener('cancel', event => {
    if (resetPasswordButton.disabled) {
        event.preventDefault();
    }
});

// Submit the new password.
resetPasswordForm.addEventListener('submit', async event => {
    event.preventDefault();

    if (!resettingUser || resetPasswordButton.disabled) {
        return;
    }

    resetPasswordError.textContent = '';

    const password =
        document.getElementById('resetPassword').value;

    const confirmPassword =
        document.getElementById('resetConfirmPassword').value;

    // Verify that both passwords match.
    if (password !== confirmPassword) {
        resetPasswordError.textContent =
            'Passwords do not match';
        return;
    }

    resetPasswordButton.disabled = true;
    cancelResetPassword.disabled = true;
    resetPasswordButton.textContent = 'Resetting...';

    try {
        const response = await authenticatedFetch(
            `/api/admin/users/${encodeURIComponent(resettingUser.id)}/password`,
            {
                method: 'PATCH',
                body: JSON.stringify({ password })
            }
        );

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || 'Unable to reset password'
            );
        }

        resetPasswordDialog.close();

        showSuccessMessage('Password reset successfully');

    } catch (error) {
        resetPasswordError.textContent = error.message;

    } finally {
        resetPasswordButton.disabled = false;
        cancelResetPassword.disabled = false;
        resetPasswordButton.textContent = 'Reset Password';
    }
});

// Close any dialog from its Cancel button.
document.querySelectorAll('[data-close-dialog]').forEach(button => {
    button.addEventListener('click', () => {
        document.getElementById(button.dataset.closeDialog).close();
    });
});

// Initialize the user management page.
verifySession();