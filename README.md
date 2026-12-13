# Warehouse Inventory Management System

**Southern New Hampshire University | CS-499 Computer Science Capstone**  
**Developer:** Danny Newkirk

## Overview

The Warehouse Inventory Management System is a full-stack inventory management solution developed as part of my Computer Science capstone at Southern New Hampshire University.

The project demonstrates the skills acquired throughout my bachelor's degree program, with an emphasis on software design and engineering, algorithms and data structures, and databases.

Originally developed as a standalone Android application, the project has evolved into a client-server system featuring a centralized REST API, MongoDB database, improved inventory searching and sorting, secure authentication mechanisms, and a browser-based administration interface.

## Features

### Android Application

- Inventory creation, viewing, editing, and deletion
- Improved inventory searching and sorting
- Configurable server connection
- Token-based authentication
- Inventory activity history
- Centralized inventory storage shared across connected clients

### Web Administration

- Administrator authentication
- Dashboard with inventory, user, and server statistics
- User account creation, editing, and deletion
- Administrative password resets
- Inventory management with searching, sorting, and pagination
- Responsive dark-themed interface
- Reusable Handlebars templates and shared JavaScript utilities

### Backend Server

- REST API built with Node.js and Express
- Centralized MongoDB database
- JWT authentication and role-based authorization
- Password hashing using bcrypt
- Inventory data validation and unique item identifiers
- Persistent database and authentication signing key storage
- Docker-based deployment

## System Architecture

The Android application and web administration interface communicate with a shared backend API. The server handles authentication, authorization, business logic, and database operations.

```mermaid
flowchart TD
    A[Android Application]
    B[Web Administration Interface]
    C[Node.js / Express REST API]
    D[(MongoDB Database)]

    A <--> C
    B <--> C
    C <--> D
```

The backend and database run within a Docker Compose environment, simplifying deployment and providing persistent storage.

## Capstone Enhancements

### Software Design and Engineering

The original standalone Android application was redesigned around a client-server architecture. Inventory operations were moved to a centralized REST API, allowing multiple clients to access the same data.

A browser-based administration interface was also developed using Handlebars, HTML, CSS, and JavaScript. Shared layouts, partials, and reusable JavaScript functions reduce duplicated code and improve maintainability.

### Algorithms and Data Structures

Inventory searching was enhanced through the use of precomputed searchable data, reducing repeated string processing during search operations.

The original and enhanced search implementations were evaluated using automated tests and performance benchmarks across different dataset sizes. Both approaches retain linear time complexity, while the enhanced implementation reduces the amount of processing required during individual searches.

### Databases

Inventory storage and user account management were migrated from local SQLite storage to a centralized MongoDB database.

Database enhancements include collection validation, unique indexes, persistent storage, and atomic inventory identifier generation. Authentication and authorization are managed through the backend rather than relying on local application data.

## Technologies

| Component | Technologies |
|---|---|
| Android Application | Java, Android SDK, Retrofit, Gson, SQLite |
| Web Administration | Handlebars, HTML, CSS, JavaScript |
| Backend | Node.js, Express |
| Database | MongoDB |
| Authentication | JSON Web Tokens, bcrypt |
| Deployment | Docker, Docker Compose |
| Testing | JUnit, performance benchmarking |
| Version Control | Git, GitHub |

## Client and Server

The client and server are maintained as independently versioned components within a single repository. This allows each component to be updated and distributed independently.

| Component | Description | Documentation |
|---|---|---|
| Client | Android inventory management application | [Client README](./client) |
| Server | REST API, database integration, and web administration | [Server README](./server) |

## Downloads and Installation

Client and server packages are distributed through the project's [GitHub Releases](https://github.com/drnewkirk/CS499-Computer-Science-Capstone-Project/releases) page.

The Android client is distributed as an APK, while the server is designed for deployment using Docker Compose.

Detailed installation and configuration instructions are available in the respective component directories.

## Screenshots

### Android Application

#### Login and Server Configuration

<p align="center">
  <img src="./Screenshots/Screenshot_20261212_152941.png" width="220" alt="Login Screen">
  <img src="./Screenshots/Screenshot_20261212_153041.png" width="220" alt="Server Settings">
</p>

#### Inventory Management

<p align="center">
  <img src="./Screenshots/Screenshot_20261212_153058.png" width="220" alt="Main Dashboard">
  <img src="./Screenshots/Screenshot_20261212_153122.png" width="220" alt="Add Item">
  <img src="./Screenshots/Screenshot_20261212_153207.png" width="220" alt="Search Inventory">
</p>

#### History and About

<p align="center">
  <img src="./Screenshots/Screenshot_20261212_153234.png" width="220" alt="Inventory History">
  <img src="./Screenshots/Screenshot_20261212_153314.png" width="220" alt="About Application">
</p>

### Web Administration Interface

The web administration interface provides centralized management of inventory and user accounts through a browser. Its dark theme is consistent with the Android application.

#### Administrator Login

<p align="center">
  <img src="./server/screenshots/login.webp" width="900" alt="Administrator Login">
</p>

#### Administration Dashboard

<p align="center">
  <img src="./server/screenshots/dashboard.webp" width="900" alt="Administration Dashboard">
</p>


## Security and Deployment

The project implements password hashing, JWT authentication, role-based authorization, database validation, and protected API endpoints.

The default server configuration is intended for educational purposes and trusted development environments. Additional security measures, including HTTPS and MongoDB authentication, are required before deploying the application in a production environment or exposing it to the public internet.

## Future Development

- Server information and diagnostics
- Centralized inventory activity logging
- Barcode scanning integration
- Expanded inventory reporting
- HTTPS and database authentication
- Expanded automated testing

## Author

**Danny Newkirk**  
Southern New Hampshire University  
Bachelor of Science in Computer Science  
Computer Science Capstone | 2026
[LinkedIn](https://www.linkedin.com/in/d-newkirk/)

## References

The following documentation and resources were consulted during the development of the Warehouse Inventory Management System, including the Android application, REST API, database integration, and supporting infrastructure.

### Android Development

1. Android Developers. (n.d.). *Connect to the network.* https://developer.android.com/develop/connectivity/network-ops/connecting

2. Android Developers. (n.d.). *ListAdapter.* https://developer.android.com/reference/androidx/recyclerview/widget/ListAdapter

3. Android Developers. (n.d.). *RecyclerView.* https://developer.android.com/develop/ui/views/layout/recyclerview

4. Android Developers. (n.d.). *Network security configuration.* https://developer.android.com/privacy-and-security/security-config

5. Android Developers. (n.d.). *Manifest.permission.* https://developer.android.com/reference/android/Manifest.permission

### Retrofit and JSON Serialization

6. Square, Inc. (n.d.). *Retrofit: A type-safe HTTP client for Android and Java.* https://square.github.io/retrofit/

7. Square, Inc. (n.d.). *Retrofit API documentation: Retrofit.Builder.* https://square.github.io/retrofit/2.x/retrofit/retrofit2/Retrofit.Builder.html

8. Square, Inc. (n.d.). *Retrofit API documentation: HTTP annotations.* https://square.github.io/retrofit/2.x/retrofit/retrofit2/http/package-summary.html

9. Square, Inc. (n.d.). *Retrofit API documentation: Call.* https://square.github.io/retrofit/2.x/retrofit/retrofit2/Call.html

10. Square, Inc. (n.d.). *Gson converter for Retrofit.* https://github.com/square/retrofit/tree/trunk/retrofit-converters/gson

11. Google. (n.d.). *Gson: A Java serialization/deserialization library.* https://github.com/google/gson

### Node.js and Express

12. OpenJS Foundation. (n.d.). *Node.js documentation.* https://nodejs.org/docs/latest/api/

13. Express.js. (n.d.). *Express documentation.* https://expressjs.com/

14. Express.js. (n.d.). *Routing.* https://expressjs.com/en/guide/routing/

15. Express.js. (n.d.). *Using middleware.* https://expressjs.com/en/guide/using-middleware/

16. Express.js. (n.d.). *Database integration.* https://expressjs.com/en/guide/database-integration/

### MongoDB

17. MongoDB, Inc. (n.d.). *MongoDB Node.js Driver documentation.* https://www.mongodb.com/docs/drivers/node/current/

18. MongoDB, Inc. (n.d.). *MongoDB Node.js Driver: CRUD operations.* https://www.mongodb.com/docs/drivers/node/current/crud/

19. MongoDB, Inc. (n.d.). *MongoDB manual.* https://www.mongodb.com/docs/manual/

### Containerization and Development Environment

20. Docker, Inc. (n.d.). *Docker Compose documentation.* https://docs.docker.com/compose/

21. Docker, Inc. (n.d.). *Docker documentation.* https://docs.docker.com/

### Algorithms and Data Structures

22. Oracle. (n.d.). *List (Java Platform SE 17).* https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/List.html

23. Oracle. (n.d.). *String (Java Platform SE 17).* https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/String.html

24. Oracle. (n.d.). *Locale (Java Platform SE 17).* https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/Locale.html

25. Oracle. (n.d.). *System.nanoTime (Java Platform SE 17).* https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/System.html#nanoTime()

26. JUnit. (n.d.). *JUnit 4.* https://junit.org/junit4/

### Authentication and Security

27. Auth0. (n.d.). *JSON Web Token (JWT).* https://jwt.io/introduction

28. Auth0. (n.d.). *node-jsonwebtoken: JSON Web Token implementation for Node.js.* https://github.com/auth0/node-jsonwebtoken

29. dcodeIO. (n.d.). *bcrypt.js: Optimized bcrypt in JavaScript.* https://github.com/dcodeIO/bcrypt.js

30. OWASP Foundation. (n.d.). *Password Storage Cheat Sheet.* https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

31. Internet Engineering Task Force. (2015). *RFC 7519: JSON Web Token (JWT).* https://www.rfc-editor.org/rfc/rfc7519

32. Square, Inc. (n.d.). *OkHttp: Interceptors.* https://square.github.io/okhttp/features/interceptors/

33. Android Developers. (n.d.). *Save simple data with SharedPreferences.* https://developer.android.com/training/data-storage/shared-preferences

34. MongoDB, Inc. (n.d.). *Indexes.* https://www.mongodb.com/docs/drivers/node/current/indexes/

### Web Administration and Templating

Additional documentation for the web administration technologies:

35. Handlebars. (n.d.). *Handlebars documentation.* https://handlebarsjs.com/guide/

36. Express Handlebars. (n.d.). *Express Handlebars documentation.* https://github.com/express-handlebars/express-handlebars

37. MDN Web Docs. (n.d.). *Using the Fetch API.* https://developer.mozilla.org/en-US/docs/Web/API/Fetch_API/Using_Fetch

38. MDN Web Docs. (n.d.). *HTMLDialogElement.* https://developer.mozilla.org/en-US/docs/Web/API/HTMLDialogElement

39. MDN Web Docs. (n.d.). *Window: sessionStorage property.* https://developer.mozilla.org/en-US/docs/Web/API/Window/sessionStorage
