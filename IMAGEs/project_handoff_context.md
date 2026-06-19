# Project Handoff Context

**Prompt for the New AI Agent:**
*Please copy and paste everything below this line into your new session.*

---

**Project Overview:**
I am building a JavaFX desktop application for an Eco-Rewards / Bottle Recycling system. The app has two main sides: an Admin side and a User (Student) side. It uses Java 21, Maven, and SQLite for the database, with a strictly code-based JavaFX UI (no FXML).

**Tech Stack:**
- **OS:** Windows
- **Language:** Java 21
- **UI Framework:** JavaFX 21 (Pure code, FXML is NOT used)
- **Database:** SQLite (JDBC) using a unified `prototype1.db` file.
- **Build Tool:** Maven (`pom.xml`)
- **Project Path:** `f:\OOP PROJECT\userprototype\userprototype`

**Architecture & Key Files:**
- `Main.java` & `MainController.java`: Entry points and view navigation.
- `db/DataStore.java`: Handles all SQLite database interactions.
- `db/SessionManager.java`: Manages the currently logged-in user session.
- `components/NotificationToast.java`: A custom toast notification system. It uses `setViewOrder(-100)` to render on the top-most UI layer.
- `views/*`: Contains all the individual screen layouts (e.g., `UserDashboard.java`, `AdminDashboard.java`, `ManageStudents.java`, etc.).

**Current State & Recent Achievements:**
1. **Database:** We decided to stick to a single unified SQLite database (eco_rewards.db) rather than separate files per user. All queries use `studentId` filtering to separate user data.
2. **Admin Side:** 
    - The Welcome popup now correctly sits at the top layer.
    - In `ManageStudents`, inactive users are greyed out.
    - In `ManageRewards`, added "Others" to the category and quick select search.
    - In `ViewReports` (Admin), turned all green icons to grey.
    - Rebuilt all report table schemas (`BottlesSubmissionReport`, `PointsSummaryReport`, `RewardsRedemptionReport`, `LeaderboardReport`) from standard `TableView` to custom `VBox`/`HBox` rendering so we can display multi-line cells (e.g., Name/ID/Course in one column) and custom coloring.
3. **User Side:**
    - Replicated the new custom `VBox`/`HBox` table structure in `ReportsView.java` so that User-side reports match the exact column structures of the Admin side.
    - Fixed the Leaderboard (`LeaderboardView.java`) to display all students starting from Rank 1, properly sorted by highest "Bottles Recycled" rather than points.

**Outstanding/Next Tasks:**
1. Check the app build and fix any remaining Java compile errors (we recently completely rewrote `ReportsView.java` to fix some duplicate injection bugs).
2. Continue with any visual polish or outstanding feature requests for the Dashboard Notifications or Settings screen.
3. Ensure the PDF Generation feature logic correctly uses the new table data structures.

---

*Note for the AI: I am continuing from a previous session. Please acknowledge this context and ask me what I would like to work on next.*
