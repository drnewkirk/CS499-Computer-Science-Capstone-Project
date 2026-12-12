# CS360-Warehouse-Inventory-App


This is an Android app I built for my CS 360 Mobile Architecture and Programming course at Southern New Hampshire University. The goal of the project was to create a warehouse inventory application that allows users to keep track of inventory, manage user accounts, and receive alerts when stock levels get too low.



## Features

### Inventory Management

* Add new inventory items.
* Edit or delete existing items.
* Update inventory quantities.
* Keep a history of inventory changes with timestamps and the user who made them.
* View reports showing inventory activity.

### User Management

The app supports three user roles:

* **Administrator** - Full access to the application, including modifying user roles and resetting passwords.
* **Manager** - Can manage inventory, delete items, and view reports.
* **Standard User** - Can view inventory and update stock quantities.

Users log in using a four digit PIN, and the app remembers the last logged in user unless they are an administrator.

### Notifications

The app can send an SMS notification when an item's quantity drops below five units. Android runtime permissions are requested before SMS features are used.

## Technologies Used

* Java
* SQLite
* Android Studio

## Database

The application uses a local SQLite database with three tables:

* **Users** - Stores account information and user roles.
* **Inventory** - Stores item names, descriptions, and quantities.
* **Inventory Logs** - Records inventory changes for reporting purposes.

## Running the Project

1. Clone the repository.
2. Open it in Android Studio.
3. Allow Gradle to finish syncing.
4. Run the app on an emulator or Android device.

The application creates a default administrator account the first time it runs.

**Username:** `admin`

**PIN:** `1111`

## About

This project was completed for **CS 360 Mobile Architecture and Programming** at **Southern New Hampshire University**. It demonstrates working with Android layouts, RecyclerViews, SQLite databases, user authentication, permissions, and SMS notifications.
