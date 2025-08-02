# Children's Rewards App

A comprehensive offline-only educational and rewards app for children built with Java in Android Studio.

## Features

### 👩‍👦 Account Management
- **Admin Account**: Force creation on first launch (username + password)
- **Child Accounts**: Admin can create multiple child accounts (name + password)
- **Secure Authentication**: Passwords stored hashed and salted
- **Offline Only**: No internet permissions or external dependencies

### 🧒 Child Dashboard
Clean dashboard with 6 main buttons:
- **💰 Rewards**: View points, euro balance, and redemption options
- **🔢 Maths**: Educational math games with multiple operations
- **📝 Spellings**: Spelling practice games
- **🏰 Maze**: Randomly generated maze puzzles
- **🎯 Shooter**: Level-based shooting game
- **🎭 Hangman**: Word guessing game
- **Logout**: Secure logout functionality

### 💰 Rewards System
- **Point Conversion**: 10 points = €1
- **Weekly Cash Limit**: Maximum €5/week cash redemption
- **Toy Redemption**: No limit on toy redemptions
- **Real-time Tracking**: Live point and balance updates

### 🎮 Games & Scoring

| Game | Levels | Scoring Rule |
|------|--------|--------------|
| **Maths** | Addition, Subtraction, Multiplication, Division → each with Beginner, Medium, Hard | 1 point per 10 correct answers |
| **Spellings** | Easy, Medium, Hard | 1 point per 10 correct spellings |
| **Maze** | Randomly generated maze, A to B | 1 point per completed level |
| **Shooter** | Level-based shooter | 1 point per level passed |
| **Hangman** | Easy, Medium, Hard | 1 point per 5 words guessed |

## Technical Architecture

### 📦 Package Structure
```
com.jdscott.rewards/
├── auth/               # Admin and child login logic
├── core/               # Base classes, constants
├── data/               # Room DB, entities, DAOs
├── games/
│   ├── maths/         # Math game implementation
│   ├── spellings/     # Spelling game (to be implemented)
│   ├── hangman/       # Hangman game (to be implemented)
│   ├── maze/          # Maze game (to be implemented)
│   └── shooter/       # Shooter game (to be implemented)
├── rewards/           # Reward logic, euro conversion
├── admin/             # Admin dashboard and management
├── child/             # Child dashboard
└── utils/             # Security utilities
```

### 🗄️ Data Model (Room Database)
- **Admin**: id, username, passwordHash
- **Child**: id, name, passwordHash
- **PointsLedger**: id, childId, type (EARN, CASH_REDEEM, TOY_REDEEM), amount, timestamp, notes
- **WeeklyLimit**: id, childId, weekStartEpoch, totalRedeemedCents
- **GameSession**: id, childId, gameType, difficulty, correct, total, startedAt, endedAt

### 🔒 Security Features
- Passwords stored hashed + salted using SHA-256
- No network permissions in AndroidManifest.xml
- Data saved in internal storage only
- SharedPreferences for sensitive configs

## Installation & Setup

### Prerequisites
- Android Studio Arctic Fox or later
- Minimum SDK: API 27 (Android 8.1)
- Target SDK: API 35 (Android 15)

### Build Instructions
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Build and run on device/emulator

### First Launch
1. App will prompt for admin account creation
2. Create admin username and password
3. Login as admin to create child accounts
4. Children can then login and play games

## Usage

### Admin Flow
1. **First Launch**: Create admin account
2. **Admin Login**: Username/password authentication
3. **Dashboard**: View all child accounts
4. **Add Children**: Create child accounts with names and passwords
5. **Monitor Progress**: View each child's points and redemption history

### Child Flow
1. **Child Login**: Name/password authentication
2. **Dashboard**: 6 game buttons + rewards
3. **Play Games**: Earn points through educational games
4. **Redeem Rewards**: Convert points to cash (€5/week limit) or toys (no limit)

## Development Status

### ✅ Completed
- [x] Project structure and dependencies
- [x] Room database setup with all entities
- [x] Admin authentication and dashboard
- [x] Child authentication and dashboard
- [x] Rewards system with point tracking
- [x] Cash and toy redemption functionality
- [x] Maths game with multiple operations and difficulties
- [x] Security utilities for password hashing
- [x] Kid-friendly UI with emojis and colors

### 🚧 In Progress
- [ ] Spellings game implementation
- [ ] Maze game with custom view
- [ ] Shooter game with canvas
- [ ] Hangman game with drawing

### 📋 Planned Features
- [ ] Game statistics and progress tracking
- [ ] Achievement system
- [ ] Parent notification system
- [ ] Backup and restore functionality
- [ ] Multiple language support

## Dependencies

### Core Android
- `androidx.appcompat:appcompat`
- `androidx.constraintlayout:constraintlayout`
- `androidx.recyclerview:recyclerview`
- `androidx.cardview:cardview`
- `com.google.android.material:material`

### Database
- `androidx.room:room-runtime`
- `androidx.room:room-compiler`

### Security
- `androidx.security:security-crypto`
- `androidx.preference:preference`

## License

This project is built for educational purposes and demonstrates a complete Android app architecture with Room database, secure authentication, and offline functionality.

## Contributing

This is a demonstration project. For educational use only.

---

**Note**: This app is designed to be completely offline and secure for children's use. All data is stored locally and no external services are required. 