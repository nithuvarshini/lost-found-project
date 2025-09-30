# Lost & Found Tracker

A comprehensive Java desktop application for managing lost and found items using Java Swing, MySQL, and JDBC.

## Features

- **User Management**: Registration, login with BCrypt password hashing
- **Item Management**: Add, search, and manage lost and found items
- **Auto-Matching**: Automatic matching between lost and found items using triggers
- **Claims System**: Users can claim items with approval workflow
- **Notifications**: Real-time notifications for matches and claim updates
- **Admin Panel**: Administrative functions for system monitoring
- **Advanced Database Features**: Stored procedures, triggers, views, and functions

## Technology Stack

- **Frontend**: Java Swing
- **Backend**: Java 17, JDBC
- **Database**: MySQL 8.0
- **Build Tool**: Maven
- **Security**: BCrypt password hashing
- **Dependencies**: MySQL Connector/J, jBCrypt

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Installation & Setup

### 1. Install MySQL

1. Download and install MySQL 8.0 from [MySQL Official Website](https://dev.mysql.com/downloads/mysql/)
2. During installation, set root password to `ROOT` (or update `config.properties` accordingly)
3. Ensure MySQL service is running
4. Add MySQL bin directory to your system PATH

### 2. Database Setup

1. Open Command Prompt as Administrator
2. Navigate to the project directory:
   ```cmd
   cd d:\NITHU_FILES\DISK_C\SEM_3\PROJECTS\dbmslostfound
   ```

3. Connect to MySQL and create the database:
   ```cmd
   mysql -u root -p
   ```
   Enter password: `ROOT`

4. Run the SQL scripts in order:
   ```sql
   source sql/schema.sql
   source sql/procedures.sql
   source sql/triggers.sql
   source sql/views.sql
   source sql/sample_data.sql
   ```

   Or run them individually:
   ```cmd
   mysql -u root -pROOT < sql/schema.sql
   mysql -u root -pROOT < sql/procedures.sql
   mysql -u root -pROOT < sql/triggers.sql
   mysql -u root -pROOT < sql/views.sql
   mysql -u root -pROOT < sql/sample_data.sql
   ```

### 3. Build and Run the Application

1. Compile the project:
   ```cmd
   mvn clean compile
   ```

2. Package the application:
   ```cmd
   mvn clean package
   ```

3. Run the application:
   ```cmd
   java -jar target/lostfound-tracker-1.0.jar
   ```

   Or use Maven:
   ```cmd
   mvn exec:java -Dexec.mainClass="com.lostfound.LostFoundApp"
   ```

## Default Login Credentials

### Admin Account
- **Email**: admin@lostfound.com
- **Password**: admin123

### Sample User Accounts
- **Email**: john@example.com, **Password**: password123
- **Email**: jane@example.com, **Password**: password123
- **Email**: bob@example.com, **Password**: password123

## Database Configuration

Update `src/main/resources/config.properties` if needed:

```properties
db.host=localhost
db.port=3306
db.name=lost_found_db
db.user=root
db.password=ROOT
```

## Application Structure

```
src/main/java/com/lostfound/
├── LostFoundApp.java          # Main application class
├── dao/                       # Data Access Objects
│   ├── UserDAO.java
│   ├── LostItemDAO.java
│   ├── FoundItemDAO.java
│   ├── ClaimDAO.java
│   ├── NotificationDAO.java
│   └── MatchDAO.java
├── model/                     # Data models
│   ├── User.java
│   ├── LostItem.java
│   ├── FoundItem.java
│   ├── Claim.java
│   ├── Notification.java
│   └── Match.java
├── ui/                        # User Interface
│   ├── LoginFrame.java
│   ├── RegisterFrame.java
│   ├── DashboardFrame.java
│   ├── LostItemsFrame.java
│   ├── FoundItemsFrame.java
│   ├── MatchesFrame.java
│   ├── ClaimsFrame.java
│   ├── NotificationsFrame.java
│   └── [Various Dialog classes]
└── util/                      # Utilities
    └── DBConnection.java
```

## Database Schema

### Core Tables
- **Users**: User accounts with roles (owner, finder, admin)
- **LostItems**: Items reported as lost
- **FoundItems**: Items reported as found
- **Claims**: Claims linking users to items
- **Notifications**: User notifications
- **Matches**: Auto-generated matches between lost/found items
- **Logs**: Audit trail for all operations

### Advanced Features
- **Stored Procedures**: AddLostItem, AddFoundItem, UpdateItemStatus, GenerateMatchReport
- **Triggers**: Auto-logging and auto-matching on item insertion
- **Views**: ActiveMatches, ClaimedItems, UserActivityReport, HighValueLostItems
- **Functions**: GetUserOpenClaims, GetUserTotalMatches

## Usage Guide

### 1. Registration & Login
- Launch the application
- Register a new account or use existing credentials
- Login to access the dashboard

### 2. Adding Items
- **Lost Items**: Click "Lost Items" → "Add Lost Item"
- **Found Items**: Click "Found Items" → "Add Found Item"
- Fill in required fields (name, location, date)

### 3. Updating Items
- **Update Lost Items**: Select your own lost item → "Update Item"
- **Update Found Items**: Select your own found item → "Update Item"
- Modify item name, category, location, or date
- **Note**: You can only update items you created

### 4. Viewing Matches
- Auto-matches appear in "View Matches"
- Confirm or reject matches as appropriate

### 5. Creating Claims
- Browse found items and click "Create Claim"
- Provide details proving ownership
- Wait for approval from item finder or admin

### 6. Notifications
- Check notification count in menu bar
- View all notifications to stay updated on matches and claims

### 7. Admin Functions (Admin users only)
- Access "Admin" menu for system logs
- View all matches across the system
- Monitor system activity

## Troubleshooting

### Database Connection Issues
1. Verify MySQL service is running
2. Check credentials in `config.properties`
3. Ensure database `lost_found_db` exists
4. Verify MySQL port (default: 3306)

### Build Issues
1. Ensure Java 17 is installed and in PATH
2. Verify Maven is installed and in PATH
3. Check internet connection for dependency downloads

### Runtime Issues
1. Check console output for error messages
2. Verify all SQL scripts were executed successfully
3. Ensure MySQL JDBC driver is in classpath

## Testing

See `testing.md` for comprehensive testing procedures and SQL test commands.

## Security Features

- **Password Hashing**: BCrypt with salt for secure password storage
- **SQL Injection Prevention**: All queries use PreparedStatements
- **Input Validation**: Client-side and server-side validation
- **Role-Based Access**: Different permissions for owners, finders, and admins

## Performance Considerations

- **Database Indexes**: Optimized queries with proper indexing
- **Connection Pooling**: Efficient database connection management
- **Lazy Loading**: Data loaded on-demand to improve performance

## Future Enhancements

- Email notifications
- Image upload and storage
- Mobile application
- REST API for web integration
- Advanced search with full-text indexing
- Geolocation-based matching

## Support

For issues or questions:
1. Check the troubleshooting section
2. Review the testing documentation
3. Examine console logs for error details
4. Verify database connectivity and schema

## License

This project is created for educational purposes as part of a database management systems course.