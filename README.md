# Personal Finance Tracker

A JavaFX application for managing personal finances, with features for tracking income, expenses, and generating financial reports.

## Prerequisites

- Java 24 or later
- Maven
- XAMPP (for MySQL database)
- macOS M1 or later

## Database Setup

1. Start XAMPP and ensure MySQL is running:

   - Open XAMPP Control Panel
   - Start MySQL service
   - Click "Shell" to open terminal

2. Create the database and tables:

   ```bash
   # Connect to MySQL (default password is empty for XAMPP)
   mysql -u root

   # Copy and paste the contents of src/main/resources/database/schema.sql
   # Or run this command:
   source /path/to/your/project/src/main/resources/database/schema.sql
   ```

3. Verify the setup:
   ```sql
   USE financeapp;
   SHOW TABLES;
   ```
   You should see: users, sessions, and transactions tables.

## Building and Running

1. Clone the repository:

   ```bash
   git clone <repository-url>
   cd financeapp
   ```

2. Build the project:

   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn javafx:run
   ```

## Features

- User registration and authentication
- Session management
- Transaction tracking (income and expenses)
- Transaction categorization
- Balance calculation
- Date range filtering
- Financial reports and statistics

## Architecture

- JavaFX for the user interface
- MySQL for data persistence
- JDBC for database connectivity
- BCrypt for password hashing
- MVC pattern implementation

## Security Features

- Password hashing using BCrypt
- Session-based authentication
- SQL injection prevention using prepared statements
- Automatic session expiration

## Troubleshooting

1. Database Connection Issues:

   - Ensure XAMPP MySQL service is running
   - Verify database credentials in DatabaseConfig.java
   - Check if database and tables exist

2. JavaFX Issues:
   - Ensure Java 24 is installed
   - Verify JavaFX dependencies in pom.xml
   - Check for M1 Mac compatibility issues

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
