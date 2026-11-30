# Adukalam 🏆🏸

**Adukalam** is a feature-rich, modern Android application built for managing sports tournaments, player rosters, live match scoring, and standings. Designed with Jetpack Compose and Material 3, Adukalam provides a seamless, professional tournament management experience with robust offline-first relational database persistence.

---

## ✨ Core Features

### 1. 👥 Player Roster Management
- **Add & Edit Players**: Manage player profiles including name, date of birth, and active/inactive status.
- **Pre-seeded Roster**: Comes pre-populated with a diverse set of default players, including traditional Tamil names.
- **Status Toggle & Deletion**: Easily activate, deactivate, or remove players from the roster.

### 2. 🏅 Advanced Tournament Setup & Fixtures
- **Multiple Formats**: Support for **Singles** and **Doubles** match formats.
- **Tournament Types**: Choose between **Single Elimination**, **Round Robin**, and **League** formats.
- **Customizable Rules**: Configure winning target points (e.g., 21 points) and best-of sets (e.g., Best of 3 or 5).
- **Automated Fixture Generation**: Instantly generates round-by-round tournament fixtures upon setup.

### 3. ⚡ Live Match Scoring
- **Interactive Scoreboard**: Real-time scoring interface with dedicated increment/decrement controls for both teams.
- **Automatic Set & Match Detection**: Detects set/match points and prompts users to conclude matches securely.
- **Match State Reset**: Automatically resets scores and set counters when transitioning to the next fixture in the tournament queue.
- **Match History**: View past and upcoming tournament fixtures directly from the scoring screen.

### 4. 📝 Point-by-Point Match Logging
- **Persistent Point History**: Every point scored or removed (`+1 Point`, `-1 Point`) is logged with timestamp, set number, and score snapshot.
- **Match Log Viewer**: Access a chronological point-by-point audit log via the match log dialog in live scoring.

### 5. 📊 Ongoing Tournament Dashboard & Standings
- **Compact Ongoing Tournament Card**: Track tournament progress (e.g., `3/5 Matches Completed`) right from the home dashboard.
- **Automated Standings & Points Table**: Real-time points table and standings calculation based on completed match results.
- **Resume & Manage**: Instantly continue matches, view standings, or reset tournaments.

---

## 🏗️ Architecture & Relational Database

Adukalam follows modern Android architecture guidelines (MVVM pattern with `ViewModel` and `StateFlow`) and uses a strictly normalized SQLite relational database (`adukalam_relational.db`) with foreign key constraints enabled:

- **`players`**: Stores player details and active status.
- **`tournaments`**: Stores tournament configuration (format, type, win points, best of sets, active status).
- **`tournament_players`**: Junction table establishing a many-to-many relationship between tournaments and selected players.
- **`fixtures`**: Stores match rounds, team matchups, statuses, result scores, and winners linked via foreign keys to the parent tournament.
- **`match_logs`**: Stores point-by-point audit logs linked to fixtures.

---

## 🛠️ Tech Stack & Libraries

- **UI**: Jetpack Compose, Material 3, Material Icons.
- **Architecture**: Android Architecture Components (`ViewModel`, `StateFlow`, `AndroidViewModel`).
- **Persistence**: SQLite `SQLiteOpenHelper` with relational foreign keys, junction tables, and transaction safety.
- **Language**: Kotlin (Coroutines, Flow).

---

## 🚀 Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/Muthuraj5107220/Adukalam.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle and run the app on an Android emulator or physical device.

---

## 📄 License

This project is 100% open-source and available under the [GNU General Public License v3.0 (GPLv3)](LICENSE).
