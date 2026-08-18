# Point of Sales (POS) & Inventory System Enterprise

A modern, enterprise-grade Point of Sales (POS) and Inventory Management System built with **Spring Boot** and **Vue.js 3**. This application is designed to be a standalone, portable system utilizing an embedded H2 database for local data storage, making it incredibly easy to deploy on any Windows machine without requiring external database installations like PostgreSQL or MySQL.

## ✨ Features

- **Dashboard**: Real-time overview of inventory metrics.
- **Product Management**: Add, edit, and delete products. Includes image upload support.
- **Sales & Transactions**: Record sales, automatically deduct stock, and print receipts/invoices.
- **Reporting**: Generate sales and inventory reports (Daily, Weekly, Monthly, Yearly).
- **Settings & Security**: Update admin credentials. Passwords are securely hashed using BCrypt.
- **Backup & Restore**: Built-in functionality to backup the database and uploaded assets as a zip file.
- **Portable Architecture**: Can run entirely locally as a standalone application.

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.1.5, Spring Data JPA, Spring Security (JWT Auth)
- **Frontend**: Vue.js 3 (Composition API), Vite, Axios, Vue Router
- **Database**: H2 Database (File-based)
- **Build Tool**: Maven, npm

## 📋 Prerequisites

To build and run this project from source, you will need:
- **Java Development Kit (JDK) 17** or higher
- **Node.js** (v16+) and **npm**
- **Maven** (optional, as the Maven wrapper can be used)

## 🚀 Getting Started (Development Mode)

If you want to run the application in a development environment with hot-reloading:

### 1. Backend (Spring Boot)
1. Navigate to the `backend` directory.
2. Run the Spring Boot application using Maven:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   The backend API will run on `http://localhost:8081` (or as configured).

### 2. Frontend (Vue.js)
1. Open a new terminal and navigate to the `frontend` directory.
2. Install dependencies:
   ```bash
   cd frontend
   npm install
   ```
3. Start the Vite development server:
   ```bash
   npm run dev
   ```
   The frontend will run on `http://localhost:5173`.

## 📦 Building for Production

This project is configured to bundle the compiled Vue.js frontend into the Spring Boot static resources, producing a single executable `.jar` file.

1. **Build the Frontend**:
   ```bash
   cd frontend
   npm run build
   ```
2. **Copy to Backend**:
   Copy everything inside `frontend/dist/` into `backend/src/main/resources/static/`.
3. **Package the Backend**:
   ```bash
   cd backend
   mvn clean package -DskipTests
   ```
4. **Run the Application**:
   The final executable jar will be located in the `backend/target/` directory.
   ```bash
   java -jar inventory-0.0.1-SNAPSHOT.jar
   ```
   Access the application at `http://localhost:8080`.

*(Alternatively, you can use the provided `Start_Aplikasi.bat` script on Windows to launch the pre-built `Aplikasi_Inventaris.jar`)*

## 📁 Project Structure

```
├── backend/               # Spring Boot backend source code
│   ├── src/main/java/     # Java source code (Controllers, Services, Models, Repositories)
│   ├── src/main/resources/# Application properties and Static assets (Frontend build)
│   └── pom.xml            # Maven configuration
├── frontend/              # Vue.js 3 frontend source code
│   ├── src/               # Vue components, router, store, and assets
│   ├── public/            # Public static files
│   └── package.json       # Node.js dependencies and scripts
├── database/              # Generated H2 database files (created at runtime)
├── uploads/               # Uploaded product images (created at runtime)
├── Aplikasi_Inventaris.jar# Compiled standalone executable JAR
└── Start_Aplikasi.bat     # Windows batch script to start the application
```

## 🔒 Security Notes

- The default credentials upon first launch are **Username:** `admin` | **Password:** `admin123`. 
- Please change these immediately in the Settings menu.
- The application uses JWT (JSON Web Tokens) for API authentication, stored in `sessionStorage` for enhanced session security on shared devices.

---
*Developed as an Enterprise-Grade POS & Inventory Solution.*
