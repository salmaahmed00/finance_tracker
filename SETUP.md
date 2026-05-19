# XAMPP and MySQL Setup Guide for FinanceApp

## Step 1: Install XAMPP

1. Download XAMPP for macOS M1:

   - Visit https://www.apachefriends.org/download.html
   - Download "XAMPP for OS X" (make sure it's the ARM64/M1 version)
   - The file will be named something like `xampp-osx-*-installer.dmg`

2. Install XAMPP:
   - Open the downloaded .dmg file
   - Drag XAMPP to your Applications folder
   - Open Terminal and run:
     ```bash
     sudo /Applications/XAMPP/xamppfiles/xampp start
     ```

## Step 2: Start MySQL Server

1. Open XAMPP Control Panel:

   ```bash
   open /Applications/XAMPP/manager-osx.app
   ```

2. In the XAMPP Control Panel:
   - Click "Start" next to MySQL
   - Wait until you see "Running" status
   - Note: If you see any port conflicts, you may need to stop any existing MySQL instances

## Step 3: Create Database and Tables

1. Open Terminal and connect to MySQL:

   ```bash
   cd /Applications/XAMPP/bin
   ./mysql -u root
   ```

2. Create and set up the database (copy and paste the following commands):

   ```sql
   -- Create and use database
   CREATE DATABASE IF NOT EXISTS financeapp;
   USE financeapp;

   -- Create users table
   CREATE TABLE IF NOT EXISTS users (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,
       username VARCHAR(50) UNIQUE NOT NULL,
       password_hash VARCHAR(255) NOT NULL,
       email VARCHAR(100) UNIQUE NOT NULL,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
   );

   -- Create sessions table
   CREATE TABLE IF NOT EXISTS sessions (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,
       user_id BIGINT NOT NULL,
       session_token VARCHAR(255) UNIQUE NOT NULL,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       expires_at TIMESTAMP NOT NULL,
       FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
   );

   -- Create transactions table
   CREATE TABLE IF NOT EXISTS transactions (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,
       user_id BIGINT NOT NULL,
       amount DECIMAL(10,2) NOT NULL,
       transaction_type ENUM('INCOME', 'EXPENSE') NOT NULL,
       category VARCHAR(50) NOT NULL,
       description TEXT,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
       FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
   );

   -- Create indexes
   CREATE INDEX idx_sessions_token ON sessions(session_token);
   CREATE INDEX idx_transactions_user_date ON transactions(user_id, created_at);
   ```

3. Verify the setup:
   ```sql
   SHOW TABLES;
   ```
   You should see three tables: `users`, `sessions`, and `transactions`

## Step 4: Configure Application

1. Verify database connection settings in `src/main/java/com/financeapp/utils/DatabaseConfig.java`:

   ```java
   private static final String URL = "jdbc:mysql://localhost:3306/financeapp";
   private static final String USER = "root";
   private static final String PASSWORD = ""; // Default XAMPP MySQL password is empty
   ```

2. Build the application:

   ```bash
   cd /path/to/your/project
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn javafx:run
   ```

## Troubleshooting

### MySQL Connection Issues

1. If you can't connect to MySQL:

   ```bash
   # Check if MySQL is running
   sudo /Applications/XAMPP/xamppfiles/xampp status

   # Restart MySQL if needed
   sudo /Applications/XAMPP/xamppfiles/xampp restart mysql
   ```

2. If you get "Access denied" errors:

   ```sql
   -- In MySQL prompt
   ALTER USER 'root'@'localhost' IDENTIFIED BY '';
   FLUSH PRIVILEGES;
   ```

3. If port 3306 is already in use:

   ```bash
   # Find process using port 3306
   sudo lsof -i :3306

   # Stop the process
   sudo kill <PID>
   ```

### Application Issues

1. If you get "Table not found" errors:

   ```sql
   -- In MySQL prompt
   USE financeapp;
   SHOW TABLES;
   -- If tables are missing, rerun the CREATE TABLE statements
   ```

2. If you get "Cannot connect to database" errors:
   - Verify XAMPP MySQL is running
   - Check database connection settings in DatabaseConfig.java
   - Try restarting XAMPP:
     ```bash
     sudo /Applications/XAMPP/xamppfiles/xampp restart
     ```

## Starting Fresh

If you need to reset everything:

1. Drop and recreate database:

   ```sql
   -- In MySQL prompt
   DROP DATABASE IF EXISTS financeapp;
   CREATE DATABASE financeapp;
   USE financeapp;
   -- Rerun all CREATE TABLE statements
   ```

2. Clean and rebuild application:
   ```bash
   mvn clean
   mvn install
   mvn javafx:run
   ```

## MySQL Database Setup

1. **Create Database**:

   - Open phpMyAdmin via XAMPP.
   - Create a new database named `financeapp`.

2. **Create Tables**:

   - Run the following SQL commands in phpMyAdmin:

     ```sql
     CREATE TABLE users (
         id BIGINT AUTO_INCREMENT PRIMARY KEY,
         username VARCHAR(50) NOT NULL UNIQUE,
         password_hash VARCHAR(255) NOT NULL,
         email VARCHAR(100) NOT NULL UNIQUE,
         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
     );

     CREATE TABLE sessions (
         id BIGINT AUTO_INCREMENT PRIMARY KEY,
         user_id BIGINT NOT NULL,
         session_token VARCHAR(255) NOT NULL UNIQUE,
         expires_at TIMESTAMP NOT NULL,
         FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
     );

     CREATE TABLE transactions (
         id BIGINT AUTO_INCREMENT PRIMARY KEY,
         user_id BIGINT NOT NULL,
         amount DECIMAL(10, 2) NOT NULL,
         transaction_type ENUM('INCOME', 'EXPENSE') NOT NULL,
         category ENUM('FOOD', 'TRANSPORTATION', 'ENTERTAINMENT', 'OTHER') NOT NULL,
         description TEXT,
         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
         FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
     );
     ```

## Running the App

1. **Start XAMPP MySQL Service**:

   - Open XAMPP Control Panel and start the MySQL service.

2. **Build and Run the JavaFX App**:
   - Use your IDE to build and run the app, ensuring all features work with the MySQL backend.
