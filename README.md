# Java Banking Application

A simple Java Swing banking application with local XML storage and authentication.

## Features

- Secure login with username/password
- Multiple account management (savings, current)
- Transaction operations (deposit, withdraw, transfer)
- Transaction history with XML storage
- CSV export functionality
- Modern UI using FlatLaf look and feel

## Prerequisites

- Java 8 or higher
- Windows/Linux/Mac OS

## Setup and Run

1. Clone the repository:
```bash
git clone [your-repo-url]
cd BankingApp
```

2. Compile the source files:
```cmd
javac -d bin -cp lib\flatlaf-3.4.jar src\*.java
```

3. Run the application:
```cmd
java -cp bin;lib\flatlaf-3.4.jar Main
```

For Linux/Mac, use : instead of ; in the classpath:
```bash
java -cp bin:lib/flatlaf-3.4.jar Main
```

## Default Users

The application comes with two default users for testing:
- Username: user1, Password: password
- Username: admin, Password: admin

## Features

1. **Authentication**
   - Secure login dialog
   - Local user management

2. **Account Management**
   - View account details
   - Multiple accounts per user
   - Automatic account creation for new users

3. **Transactions**
   - Deposit funds
   - Withdraw funds
   - Transfer between accounts
   - Transaction history
   - CSV export

4. **Data Storage**
   - XML-based local storage
   - Transaction history persistence
   - Account data persistence

## Project Structure

```
BankingApp/
├── src/
│   ├── Main.java           # Application entry point
│   ├── BankUI.java        # Main banking interface
│   ├── AuthDialog.java    # Login dialog
│   ├── Account.java       # Account model
│   ├── Transaction.java   # Transaction model
│   └── BankData.java      # XML data management
├── lib/
│   └── flatlaf-3.4.jar    # FlatLaf look and feel
├── bin/                   # Compiled class files
└── data/                  # XML storage directory
```

## Dependencies

- [FlatLaf](https://www.formdev.com/flatlaf/) - Modern Look and Feel library for Java Swing