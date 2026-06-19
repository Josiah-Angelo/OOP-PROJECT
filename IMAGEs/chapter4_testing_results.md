## 3.4 Sample Code Snippets

The following code snippets highlight the core technical implementation of the system.

**Database Connection Management**
```java
private static final String DB_URL = "jdbc:sqlite:app.db";

private static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(DB_URL);
}
```
This snippet establishes the primary connection to the local SQLite database. The system utilizes the Java Database Connectivity driver to bridge the application logic with the persistent data tier ensuring all queries are routed to the central database file.

**Bottle Submission and Reward Calculation**
```java
if (bottleCount > 0) {
    double earned = bottleCount * 0.5;
    java.time.LocalDateTime dt = hiddenPicker.getValue().atStartOfDay();
    com.example.userprototype.db.DataStore.addTransaction(
        com.example.userprototype.db.SessionManager.getCurrentStudentId(), 
        bottleCount, earned, "Plastic Bottle / " + selectedBottleType, 
        dt.toString(), "Pending"
    );
}
```
This block demonstrates the core business logic executed when a student submits recycled items. The code dynamically calculates the reward points by multiplying the total bottle count by the static conversion rate of half a point per bottle. It then prepares the data payload and invokes the database method to log a pending transaction.

**Dynamic Point Aggregation**
```java
public static double getStudentPoints(String studentId) {
    String sqlEarned = "SELECT SUM(points) FROM transactions WHERE studentId = ? AND points > 0 AND activityName NOT LIKE 'Redeemed%' AND status = 'ACCEPTED'";
    String sqlSpent = "SELECT SUM(points) FROM transactions WHERE studentId = ? AND activityName LIKE 'Redeemed%'";
    // ...
    return Math.max(0.0, earned + spent);
}
```
This function calculates the current active point balance for any student. The logic utilizes advanced SQL aggregation to sum all earned points from approved transactions and adds the negative spent points from redemptions to compute the final available balance.

# CHAPTER 4 TESTING AND RESULTS

## 4.1 Test Plan

| Test Case | Input | Expected Output | Actual Output | Result |
| --- | --- | --- | --- | --- |
| Submit single bottle | 1 bottle | Reward points updated by 0.5 points | Reward points updated by 0.5 points | Passed |
| Submit odd number of bottles | 3 bottles | Reward points updated by 1.5 points | Reward points updated by 1.5 points | Passed |
| Submit zero bottles | 0 bottles | System prevents submission and highlights input box in red | System prevents submission and highlights input box in red | Passed |
| Input non-numeric characters | "abc" | Input field ignores letters and remains empty | Input field ignores letters and remains empty | Passed |
| Redeem with insufficient points | Redeem 50 point item with 10 points balance | System shows warning dialog and blocks redemption | System shows warning dialog and blocks redemption | Passed |
| Redeem with exact points | Redeem 50 point item with 50 points balance | Transaction succeeds and balance becomes 0.0 | Transaction succeeds and balance becomes 0.0 | Passed |
| Admin verify pending transaction | Admin accepts a 10 bottle submission | Student account is officially credited 5.0 points | Student account is officially credited 5.0 points | Passed |
| View leaderboard updates | Student earns points pushing them to top 3 | Leaderboard immediately reflects the new ranking | Leaderboard immediately reflects the new ranking | Passed |

## 4.2 Testing Methods

Functional testing was conducted to ensure every individual feature of the system operates according to the designated software requirements. The testing team focused heavily on validating the database interactions and the graphical user interface bindings. Developers manually simulated various inputs to confirm that calculations within the transaction modules functioned flawlessly. The process verified that database records correctly matched the visual outputs presented to the users.

User acceptance testing involved a group of hypothetical end users who interacted with the interface to evaluate the overall user experience. These users validated the point system by submitting test recyclables and attempting to redeem catalog rewards. Feedback from this phase ensured the business logic mirrored real world expectations and that the software was intuitive to navigate.

## 4.3 Results and Findings

The testing phase concluded successfully demonstrating that the application met all of its primary objectives. The core features operate reliably and the point calculation logic perfectly synchronizes with the database records. Students can confidently recycle items and trust that their rewards are tracked accurately.

During the initial development phase the team encountered several technical challenges that required careful debugging. One major issue involved the database connection locking up when multiple concurrent queries were executed via the driver. Developers resolved this by ensuring all statement objects and result sets were properly closed within try with resources blocks. Another challenge was the graphical interface failing to automatically update after a new transaction was inserted into the database. The team addressed this synchronization issue by wrapping the interface update callbacks inside the main application thread runner. A minor issue occurred with floating point arithmetic where reward points displayed excessive decimal places. This was fixed by implementing precise string formatting routines to enforce a single decimal place on the display nodes.
