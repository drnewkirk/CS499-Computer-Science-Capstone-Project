/*
 * inventory.js
 * Danny Newkirk
 * SNHU CS-499
 * Date: December 14, 2026
 * Version: 1.0
 */

let inventoryItems = [];
let filteredItems = [];
let currentPage = 1;
let pageSize = 25;
let editingItem = null;
let deletingItem = null;

// Retrieve inventory from the API.
async function loadInventory() {
    const errorMessage = document.getElementById('inventoryError');

    errorMessage.textContent = '';

    try {
        const response = await authenticatedFetch('/api/inventory');

        if (!response) return;

        if (!response.ok) {
            throw new Error('Unable to retrieve inventory');
        }

        inventoryItems = await response.json();

        filterInventory();

    } catch (error) {
        errorMessage.textContent = error.message;
    }
}

// Filter and sort inventory records.
function filterInventory() {
    const query = document.getElementById('inventorySearch')
        .value.trim().toLowerCase();

    const sort = document.getElementById('inventorySort').value;

    const searchDescriptions =
        document.getElementById('searchDescriptions').checked;

    const items = inventoryItems.filter(item =>
        item.name.toLowerCase().includes(query) ||
        String(item.id).includes(query) ||
        (searchDescriptions &&
            (item.description || '').toLowerCase().includes(query))
    );

    switch (sort) {
        case 'name-asc':
            items.sort((a, b) => a.name.localeCompare(b.name));
            break;

        case 'name-desc':
            items.sort((a, b) => b.name.localeCompare(a.name));
            break;

        case 'id-asc':
            items.sort((a, b) => a.id - b.id);
            break;

        case 'id-desc':
            items.sort((a, b) => b.id - a.id);
            break;

        case 'quantity-asc':
            items.sort((a, b) => a.quantity - b.quantity);
            break;

        case 'quantity-desc':
            items.sort((a, b) => b.quantity - a.quantity);
            break;

        case 'date-asc':
            items.sort((a, b) => new Date(a.date) - new Date(b.date));
            break;

        case 'date-desc':
            items.sort((a, b) => new Date(b.date) - new Date(a.date));
            break;
    }

    filteredItems = items;
    currentPage = 1;

    renderPage();
}

// Display the current page of inventory results.
function renderPage() {
    const totalPages = Math.max(
        1, Math.ceil(filteredItems.length / pageSize)
    );

    currentPage = Math.max(1, Math.min(currentPage, totalPages));

    const start = (currentPage - 1) * pageSize;
    const end = Math.min(start + pageSize, filteredItems.length);

    renderInventory(filteredItems.slice(start, end));

    document.getElementById('inventoryResults').textContent =
        filteredItems.length === 0
            ? 'No matching items'
            : `Showing ${start + 1}-${end} of ${filteredItems.length} items`;

    document.getElementById('pageInfo').textContent =
        `Page ${currentPage} of ${totalPages}`;

    document.getElementById('previousPage').disabled =
        currentPage === 1;

    document.getElementById('nextPage').disabled =
        currentPage === totalPages;
}

// Populate the inventory table.
function renderInventory(items) {
    const tableBody = document.getElementById('inventoryTableBody');

    tableBody.replaceChildren();

    items.forEach(item => {
        const row = document.createElement('tr');

        appendCell(row, item.id);
        appendCell(row, item.name);

        const quantityCell = appendCell(row, item.quantity);

        if (item.quantity === 0) {
            quantityCell.className = 'status-offline';
        }

        appendCell(row, formatDate(item.date));

        const actionsCell = document.createElement('td');
        const actions = document.createElement('div');

        actions.className = 'table-actions';

        const editButton = document.createElement('button');

        editButton.textContent = 'Edit';
        editButton.className = 'edit-button';

        editButton.addEventListener('click', () => {
            openEditDialog(item);
        });

        actions.appendChild(editButton);
        const deleteButton = document.createElement('button');

        deleteButton.textContent = 'Delete';
        deleteButton.className = 'delete-button';

        deleteButton.addEventListener('click', () => {
            openDeleteDialog(item);
        });

        actions.appendChild(deleteButton);
        actionsCell.appendChild(actions);
        row.appendChild(actionsCell);

        tableBody.appendChild(row);
    });
}

// Format inventory dates for display.
function formatDate(value) {
    if (!value) {
        return '-';
    }

    const date = new Date(value);

    return Number.isNaN(date.getTime())
        ? value
        : date.toLocaleDateString();
}


// Add inventory dialog controls.
const addItemDialog = document.getElementById('addItemDialog');
const addItemForm = document.getElementById('addItemForm');
const addItemError = document.getElementById('addItemError');
const createItemButton = document.getElementById('createItemButton');
const cancelAddItem = document.getElementById('cancelAddItem');

document.getElementById('addItemButton')
    .addEventListener('click', () => {
        addItemForm.reset();
        addItemError.textContent = '';
        addItemDialog.showModal();
    });

cancelAddItem.addEventListener('click', () => {
    addItemDialog.close();
});

addItemDialog.addEventListener('close', () => {
    addItemForm.reset();
    addItemError.textContent = '';
});

addItemDialog.addEventListener('cancel', event => {
    if (createItemButton.disabled) {
        event.preventDefault();
    }
});

// Submit a new inventory item.
addItemForm.addEventListener('submit', async event => {
    event.preventDefault();

    if (createItemButton.disabled) {
        return;
    }

    const item = {
        name: document.getElementById('newItemName').value.trim(),
        quantity: document.getElementById('newItemQuantity').valueAsNumber,
        description: document.getElementById('newItemDescription').value.trim()
    };

    addItemError.textContent = '';

    if (!item.name) {
        addItemError.textContent = 'Item name is required';
        return;
    }

    if (!Number.isInteger(item.quantity) || item.quantity < 0) {
        addItemError.textContent =
            'Quantity must be a non-negative integer';
        return;
    }

    createItemButton.disabled = true;
    cancelAddItem.disabled = true;
    createItemButton.textContent = 'Adding...';

    try {
        const response = await authenticatedFetch('/api/inventory', {
            method: 'POST',
            body: JSON.stringify(item)
        });

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || 'Unable to create inventory item'
            );
        }

        addItemDialog.close();

        await loadInventory();

        showSuccessMessage('Inventory item added successfully');

    } catch (error) {
        addItemError.textContent = error.message;

    } finally {
        createItemButton.disabled = false;
        cancelAddItem.disabled = false;
        createItemButton.textContent = 'Add Item';
    }
});

// Edit inventory dialog controls.
const editItemDialog = document.getElementById('editItemDialog');
const editItemForm = document.getElementById('editItemForm');
const editItemError = document.getElementById('editItemError');
const saveItemButton = document.getElementById('saveItemButton');
const cancelEditItem = document.getElementById('cancelEditItem');

// Submit inventory item changes.
editItemForm.addEventListener('submit', async event => {
    event.preventDefault();

    if (!editingItem || saveItemButton.disabled) {
        return;
    }

    const item = {
        name: document.getElementById('editItemName').value.trim(),
        quantity: document.getElementById('editItemQuantity').valueAsNumber,
        description: document.getElementById('editItemDescription').value.trim(),
        date: editingItem.date
    };

    editItemError.textContent = '';

    if (!item.name) {
        editItemError.textContent = 'Item name is required';
        return;
    }

    if (!Number.isInteger(item.quantity) || item.quantity < 0) {
        editItemError.textContent =
            'Quantity must be a non-negative integer';
        return;
    }

    saveItemButton.disabled = true;
    cancelEditItem.disabled = true;
    saveItemButton.textContent = 'Saving...';

    try {
        const response = await authenticatedFetch(
            `/api/inventory/${encodeURIComponent(editingItem.id)}`,
            {
                method: 'PUT',
                body: JSON.stringify(item)
            }
        );

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || 'Unable to update inventory item'
            );
        }

        editItemDialog.close();

        await loadInventory();

        showSuccessMessage('Inventory item updated successfully');

    } catch (error) {
        editItemError.textContent = error.message;

    } finally {
        saveItemButton.disabled = false;
        cancelEditItem.disabled = false;
        saveItemButton.textContent = 'Save Changes';
    }
});

// Populate the dialog with the selected item.
function openEditDialog(item) {
    editingItem = item;

    editItemError.textContent = '';

    document.getElementById('editItemName').value =
        item.name;

    document.getElementById('editItemQuantity').value =
        item.quantity;

    document.getElementById('editItemDescription').value =
        item.description || '';

    editItemDialog.showModal();
}

cancelEditItem.addEventListener('click', () => {
    editItemDialog.close();
});

editItemDialog.addEventListener('close', () => {
    editingItem = null;
    editItemForm.reset();
    editItemError.textContent = '';
});

editItemDialog.addEventListener('cancel', event => {
    if (saveItemButton.disabled) {
        event.preventDefault();
    }
});
// Delete inventory dialog controls.
const deleteItemDialog = document.getElementById('deleteItemDialog');
const deleteItemError = document.getElementById('deleteItemError');
const cancelDeleteItem = document.getElementById('cancelDeleteItem');
const confirmDeleteItem = document.getElementById('confirmDeleteItem');

// Permanently delete the selected inventory item.
confirmDeleteItem.addEventListener('click', async () => {
    if (!deletingItem || confirmDeleteItem.disabled) {
        return;
    }

    deleteItemError.textContent = '';

    confirmDeleteItem.disabled = true;
    cancelDeleteItem.disabled = true;
    confirmDeleteItem.textContent = 'Deleting...';

    try {
        const response = await authenticatedFetch(
            `/api/inventory/${encodeURIComponent(deletingItem.id)}`,
            {
                method: 'DELETE'
            }
        );

        if (!response) return;

        const data = await response.json();

        if (!response.ok) {
            throw new Error(
                data.error || 'Unable to delete inventory item'
            );
        }

        deleteItemDialog.close();

        await loadInventory();

        showSuccessMessage('Inventory item deleted successfully');

    } catch (error) {
        deleteItemError.textContent = error.message;

    } finally {
        confirmDeleteItem.disabled = false;
        cancelDeleteItem.disabled = false;
        confirmDeleteItem.textContent = 'Delete Item';
    }
});

// Display the selected item for confirmation.
function openDeleteDialog(item) {
    deletingItem = item;

    deleteItemError.textContent = '';

    document.getElementById('deleteItemName').textContent =
        item.name;

    document.getElementById('deleteItemId').textContent =
        `Item ID: ${item.id}`;

    document.getElementById('deleteItemQuantity').textContent =
        `Quantity: ${item.quantity}`;

    deleteItemDialog.showModal();
}

cancelDeleteItem.addEventListener('click', () => {
    deleteItemDialog.close();
});

deleteItemDialog.addEventListener('close', () => {
    deletingItem = null;
    deleteItemError.textContent = '';
});

deleteItemDialog.addEventListener('cancel', event => {
    if (confirmDeleteItem.disabled) {
        event.preventDefault();
    }
});

// Register dashboard event listeners.
document.getElementById('inventorySearch')
    .addEventListener('input', filterInventory);

document.getElementById('inventorySort')
    .addEventListener('change', filterInventory);

document.getElementById('searchDescriptions')
    .addEventListener('change', filterInventory);

document.getElementById('previousPage')
    .addEventListener('click', () => {
        currentPage--;
        renderPage();
    });

document.getElementById('nextPage')
    .addEventListener('click', () => {
        currentPage++;
        renderPage();
    });

document.getElementById('pageSize')
    .addEventListener('change', event => {
        pageSize = Number(event.target.value);
        currentPage = 1;
        renderPage();
    });

// Initialize the inventory dashboard.
verifyAdminSession(loadInventory);