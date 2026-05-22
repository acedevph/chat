# Chat Application Simulation
**Package:** `chat` | **Main Class:** `ChatApplication`

---

## Description
A console-based chat simulation where users can register, log in, send messages to each other, view chat history by conversation, and search through messages by keyword. All messages are saved to a file and automatically reloaded on the next startup.

---

## Features
- Register new users with a unique username
- Login with username
- Send messages to other users
- View inbox (all received messages)
- View full conversation history with a specific user
- Search messages by keyword with result highlighting
- List all registered users with online/offline status
- Messages are saved to `chat_history.txt` automatically
- Chat history is loaded back on every startup

---

## File Structure
```
chat/
├── User.java            ← User entity (username, display name, online status)
├── Message.java         ← Message entity (sender, receiver, content, timestamp)
└── ChatApplication.java ← Main class
```

---

## How to Compile & Run

**Step 1 — Create output folder**
```bash
mkdir -p out/chat
```

**Step 2 — Compile**
```bash
javac -d out/chat chat/*.java
```

**Step 3 — Run**
```bash
java -cp out/chat chat.ChatApplication
```

---

## How to Use
1. Start the program
2. Choose **Register** to create a new user, or **Login** with an existing username
3. After logging in, use the menu to send messages, view your inbox, or search

---

## Generated Files
| File | Description |
|------|-------------|
| `chat_history.txt` | All messages saved here; reloaded automatically on startup |

---

## Common Errors
| Error | Fix |
|-------|-----|
| `package chat does not match` | Make sure files are inside a folder named exactly `chat` |
| `Username already taken` | Choose a different username during registration |
| `User not found` | Make sure the recipient is registered before sending a message |
