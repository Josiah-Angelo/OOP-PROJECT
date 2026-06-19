# CHAPTER 2: SYSTEM ANALYSIS AND DESIGN

## 2.1 System Overview

The Sprout Eco-Community System is a desktop application designed to incentivize students to recycle plastic bottles by rewarding them with points that can be redeemed for various items. The system operates on a role-based architecture serving two primary users: **Students** and **Administrators**.

**Student Workflow:**
1. **Launch & Authentication:** The student launches the application and is presented with a login screen. They can either log in using their credentials (Mobile/Email and Password) or register a new account. They also set up security questions for account recovery.
2. **Dashboard Navigation:** Upon logging in, the student is greeted by an interactive, animated dashboard showing their current point balance, recent activity, and overall eco-progress.
3. **Primary Action (Submitting Bottles):** The student navigates to the "Submit Bottles" tab, inputs the number of plastic bottles they wish to recycle, and submits the transaction. The transaction goes into a pending state awaiting Admin approval.
4. **Redeeming Rewards:** The student can browse the "Rewards" catalog. If they have accumulated enough points from approved bottle submissions, they can redeem a reward. This action immediately deducts points and logs a redemption transaction.
5. **Tracking Progress:** Students can view their ranking on the global "Leaderboard" and modify their account details via the "Settings" tab.

**Administrator Workflow:**
1. **Launch & Authentication:** The Admin logs in through a dedicated Admin portal using a secure Admin ID and Password.
2. **Dashboard Overview:** The Admin dashboard provides high-level metrics: total active students, total bottles recycled, and total points issued.
3. **Transaction Verification:** The Admin reviews pending bottle submissions from students. Approving a submission officially credits the points to the respective student's account.
4. **Reward & Student Management:** The Admin can add, edit, archive, or delete items in the rewards catalog. They can also view, manage, or deactivate student accounts.
5. **Reporting:** The Admin can generate analytical reports (e.g., Bottle Submission Reports, Points Summaries, Leaderboards) categorized by specific timeframes (Today, This Week, This Month).

---

## 2.2 Use Case Diagram

The primary actors interacting with the system are the **Student** and the **Admin**.

```mermaid
usecaseDiagram
    actor Student
    actor Admin

    package "Sprout System" {
        usecase "Register Account" as UC1
        usecase "Login" as UC2
        usecase "Recover Password" as UC3
        usecase "Submit Bottles" as UC4
        usecase "View Leaderboard" as UC5
        usecase "Redeem Rewards" as UC6
        usecase "Manage Profile & Settings" as UC7
        usecase "View Notifications" as UC8
        
        usecase "Verify Transactions" as UC9
        usecase "Manage Rewards" as UC10
        usecase "Manage Students" as UC11
        usecase "Generate Reports" as UC12
        usecase "Manage System Settings" as UC13
    }

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6
    Student --> UC7
    Student --> UC8

    Admin --> UC2
    Admin --> UC3
    Admin --> UC9
    Admin --> UC10
    Admin --> UC11
    Admin --> UC12
    Admin --> UC13
```

---

## 2.3 Use Case Description

| Use Case | Actor | Description |
| :--- | :--- | :--- |
| **Register Account** | Student | Allows a new student to create an account by providing basic details (ID, Name, Course, Mobile). |
| **Login** | Student, Admin | Authenticates the user based on their credentials and routes them to the appropriate dashboard. |
| **Recover Password** | Student, Admin | Allows a user who forgot their password to reset it by answering predefined security questions. |
| **Submit Bottles** | Student | Student inputs a bottle count to be recycled, which generates a pending transaction. |
| **View Leaderboard** | Student | Displays the top recyclers based on points earned over specific timeframes (Weekly, Monthly, All-Time). |
| **Redeem Rewards** | Student | Allows a student to exchange accumulated points for items in the reward catalog. Deducts points and updates reward stock. |
| **Manage Profile** | Student | Allows the student to update their email, course, mobile number, password, and profile picture. |
| **View Notifications** | Student | Displays system alerts, such as when a bottle submission is approved or rejected by an Admin. |
| **Verify Transactions**| Admin | Allows the Admin to review, accept, or reject pending bottle submissions made by students. |
| **Manage Rewards** | Admin | Allows the Admin to add new rewards, edit existing ones, update stock, or archive unavailable items. |
| **Manage Students** | Admin | Allows the Admin to view all registered students and deactivate/reactivate accounts if necessary. |
| **Generate Reports** | Admin | Generates analytical reports regarding bottle submissions, redemptions, and system engagement. |

---

## 2.4 Data Flow Diagram (DFD)

### Context Diagram (Level 0)

```mermaid
graph TD
    S([Student]) -- "Bottle Submission\nRegistration Data\nRedemption Request" --> Sys((Sprout Eco-System))
    Sys -- "Points Update\nNotifications\nReward Confirmation" --> S

    A([Administrator]) -- "Approvals/Rejections\nReward Updates\nSystem Config" --> Sys
    Sys -- "Pending Submissions\nSystem Reports\nAnalytics" --> A
```

### Level 1 DFD

```mermaid
graph TD
    S([Student]) -->|Credentials| P1(1.0 Authentication)
    A([Administrator]) -->|Credentials| P1
    P1 -->|Query/Update| D1[(Users DB)]
    
    S -->|Bottle Count| P2(2.0 Process Submission)
    P2 -->|Save Pending Transaction| D2[(Transactions DB)]
    
    A -->|Approval Decision| P3(3.0 Verify Transaction)
    D2 -->|Fetch Pending| P3
    P3 -->|Update Status| D2
    P3 -->|Add Notification| D4[(Notifications DB)]
    
    S -->|Reward Request| P4(4.0 Process Redemption)
    P4 -->|Check Balance| D2
    P4 -->|Check/Update Stock| D3[(Rewards DB)]
    P4 -->|Log Redemption| D2
    
    A -->|Reward Details| P5(5.0 Manage Rewards)
    P5 -->|Update Catalog| D3
    
    A -->|Report Parameters| P6(6.0 Generate Reports)
    D2 -->|Transaction Data| P6
    D1 -->|User Data| P6
```

---

## 2.5 Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    STUDENTS {
        string id PK
        string name
        string course
        string email
        string mobile
        string password
        string lucky_number
        string birth_city
        string childhood_nickname
        string profile_picture
        string created_at
        int is_deleted
        int is_logged_in
    }

    ADMINS {
        string id PK
        string name
        string password
        string lucky_number
        string birth_city
        string childhood_nickname
        string profile_picture
        string created_at
    }

    TRANSACTIONS {
        int id PK
        string studentId FK
        int bottles
        real points
        string activityName
        string date
        string status
    }

    REWARDS {
        int id PK
        string name
        string category
        real pointsRequired
        string description
        int stock
        string stockStatus
        int is_active
        int is_archived
        string image_path
    }

    NOTIFICATIONS {
        int id PK
        string studentId FK
        string message
        int is_read
        string date
    }

    STUDENTS ||--o{ TRANSACTIONS : "creates"
    STUDENTS ||--o{ NOTIFICATIONS : "receives"
```

---

## 2.6 Database Design

### Table: `students`
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | TEXT (PK) | Primary key, unique Student ID number. |
| `name` | TEXT | Full name of the student. |
| `course` | TEXT | Enrolled course/section. |
| `email` | TEXT | Email address for contact. |
| `mobile` | TEXT | Mobile phone number. |
| `password` | TEXT | Encrypted/Plaintext password for login. |
| `lucky_number` | TEXT | Security question answer. |
| `birth_city` | TEXT | Security question answer. |
| `childhood_nickname` | TEXT | Security question answer. |
| `profile_picture` | TEXT | Base64 encoded string of the user's avatar. |
| `created_at` | TEXT | Timestamp of account creation. |
| `is_deleted` | INTEGER | Flag indicating if the account is deactivated (0=False, 1=True). |
| `is_logged_in` | INTEGER | Active session flag (0=False, 1=True). |

### Table: `admins`
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | TEXT (PK) | Primary key, unique Admin ID number. |
| `name` | TEXT | Full name of the administrator. |
| `password` | TEXT | Encrypted/Plaintext password for login. |
| `lucky_number` | TEXT | Security question answer. |
| `birth_city` | TEXT | Security question answer. |
| `childhood_nickname` | TEXT | Security question answer. |
| `profile_picture` | TEXT | Base64 encoded string of the admin's avatar. |
| `created_at` | TEXT | Timestamp of account creation. |

### Table: `transactions`
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | INTEGER (PK) | Auto-incrementing primary key. |
| `studentId` | TEXT (FK) | Foreign key linking to the `students` table. |
| `bottles` | INTEGER | Number of bottles submitted (0 if a redemption transaction). |
| `points` | REAL | Points awarded (positive) or deducted for redemption (negative). |
| `activityName` | TEXT | Description of the activity (e.g., "Plastic Bottle / Large", "Redeemed - Eco Tumbler"). |
| `date` | TEXT | Timestamp of the transaction. |
| `status` | TEXT | Current state of the transaction (e.g., 'PENDING', 'ACCEPTED', 'REJECTED'). |

### Table: `rewards`
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | INTEGER (PK) | Auto-incrementing primary key. |
| `name` | TEXT | Name of the reward item. |
| `category` | TEXT | Category grouping (e.g., Supplies, Merchandise). |
| `pointsRequired`| REAL | Cost in points to redeem the item. |
| `description` | TEXT | Detailed description of the reward. |
| `stock` | INTEGER | Available quantity. |
| `stockStatus` | TEXT | Visual indicator state (e.g., 'HIGH', 'MID', 'LOW', 'NONE'). |
| `is_active` | INTEGER | Flag to toggle active display status (0=False, 1=True). |
| `is_archived` | INTEGER | Flag to soft-delete the reward (0=False, 1=True). |
| `image_path` | TEXT | Absolute or relative path to the reward's image asset. |

### Table: `notifications`
| Field | Type | Description |
| :--- | :--- | :--- |
| `id` | INTEGER (PK) | Auto-incrementing primary key. |
| `studentId` | TEXT (FK) | Foreign key linking to the `students` table. |
| `message` | TEXT | The content of the notification to display. |
| `is_read` | INTEGER | Read status flag (0=Unread, 1=Read). |
| `date` | TEXT | Timestamp of the notification creation. |

---

## 2.7 System Architecture

The application is built using a **3-Tier Architecture** to separate concerns, ensure modularity, and facilitate maintainability. 

### 1. Presentation Tier (UI Layer)
This layer handles all user interactions, graphics rendering, and animations. It is strictly responsible for "how things look."
- **Technology:** JavaFX
- **Implementation in Codebase:** The entire `com.example.userprototype.views` and `com.example.userprototype.components` packages map to this tier. Classes such as `CombinedDashboardView.java`, `SubmitBottlesView.java`, `ManageRewards.java`, and `Sidebar.java` define the visual structure (VBox, HBox, StackPane) and animations (Timeline, KeyFrame) without directly performing database queries.

### 2. Logic Tier (Business/Application Layer)
This layer acts as the bridge between the UI and the Database. It enforces business rules (e.g., checking if stock is greater than 0 before allowing a redemption, validating passwords, routing navigation).
- **Technology:** Java Core Classes & Controllers
- **Implementation in Codebase:** 
  - `MainController.java` acts as the central router managing the state of the application and transitioning between views.
  - `SessionManager.java` manages active user state and authorization context.
  - Form validation rules embedded in specific view constructors that prevent database insertion if criteria are not met.

### 3. Data Tier (Database Layer)
This layer manages the persistence, retrieval, and schema structure of application data.
- **Technology:** SQLite Database (`app.db`) and JDBC
- **Implementation in Codebase:** The `com.example.userprototype.db.DataStore.java` class is the sole gateway to the Data Tier. It manages the JDBC `Connection`, initializes the SQL schemas (`CREATE TABLE IF NOT EXISTS`), and contains all the Prepared Statements (`INSERT`, `UPDATE`, `SELECT`) required by the Logic Tier. By centralizing SQL queries here, the Presentation and Logic tiers remain entirely decoupled from the underlying database implementation.
