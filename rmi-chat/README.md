# Java RMI Multi-User Chat System

**Haramaya University**  
College of Computing and Informatics  
Introduction to Distributed Systems — Group Mini Project

---

**Group 2**

| # | Name | ID |
|---|------|----|
| 1 | Atronos Sisay | 0761/16 |
| 2 | Beka Girma | 0821/16 |
| 3 | Eleni Zenebe | 1115/16 |
| 4 | Abu Kaba | 0558/16 |
| 5 | Muhajir Bashir | 2077/16 |

Submission Date: **May 23, 2026**  
Submit to: firomsakebede2005@gmail.com

---

A multi-user chat application built with **Java RMI (Remote Method Invocation)**.  
Multiple clients connect to a central server and exchange messages in real time.

---

## Project Structure

```
rmi-chat/
├── ChatInterface.java   # Remote interface — methods clients call on the server
├── ClientCallback.java  # Callback interface — server pushes messages to clients
├── ChatServer.java      # Server — manages clients, broadcasts messages
├── ChatClient.java      # Client — connects, sends and receives messages
├── TestChat.java        # Automated test — simulates 5 users chatting
├── USER_GUIDE.md        # Quick start guide for users
└── README.md
```

---

## How It Works

```
  Client (Atronos)              Server               Client (Beka)
  ────────────────             ────────             ────────────────
  sendMessage()   ──────────▶  broadcast  ────────▶  receiveMessage()
  (stub call)                  to all               (callback)
```

1. The **server** exports a `ChatInterface` remote object and binds it in the RMI registry on port `1099`.
2. Each **client** exports itself as a `ClientCallback` remote object so the server can push messages back to it.
3. When a client calls `sendMessage()`, the server calls `receiveMessage()` on every connected client — delivering the message in real time.

---

## RMI Concepts Used

| Concept | Where |
|---|---|
| Remote Interface | `ChatInterface`, `ClientCallback` |
| Server Export | `ChatServer extends UnicastRemoteObject` |
| Client Callback | `ChatClient extends UnicastRemoteObject` |
| RMI Registry | `LocateRegistry.createRegistry()` / `lookup()` |
| Stub & Skeleton | Automatic — handled by the JVM/RMI runtime |
| Concurrent clients | `ConcurrentHashMap` for thread-safe client map |

---

## Quick Start

### 1. Compile
```bash
javac ChatInterface.java ClientCallback.java ChatServer.java ChatClient.java
```

### 2. Start the Server (one machine only)
```bash
java ChatServer
```
```
RMI registry started on port 1099
ChatServer is ready. Waiting for clients...
Service bound as: ChatService
```

### 3. Connect Clients
Same machine (testing):
```bash
java ChatClient
```
Different machine (across network):
```bash
java ChatClient 192.168.1.5
```

### 4. Chat
```
Enter your username: Atronos
Atronos> Hello everyone!
Atronos> /users
Atronos> /quit
```

---

## Client Commands

| Command  | Description                     |
|----------|---------------------------------|
| `/users` | List all currently online users |
| `/quit`  | Disconnect from the server      |
| `Ctrl+C` | Force quit (auto-disconnects)   |

---

## Run Automated Tests

Make sure the server is running, then:
```bash
javac TestChat.java
java TestChat
```

Tests cover 5 users — **Atronos, Beka, Eleni, Abu, Muhajir**:
- All users join and receive join notifications
- Messages delivered to all connected users
- `/users` lists all connected clients
- Duplicate usernames are rejected
- Leave notifications sent to remaining users
- User removed from list after disconnect

```
Results: 28 passed, 0 failed
```

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Connection refused` | Make sure the server is running and IP is correct |
| `Username already taken` | Choose a different username |
| Messages not appearing | Check port 1099 is open in your firewall |
| Server crashed | Restart server — clients reconnect with Step 3 |
