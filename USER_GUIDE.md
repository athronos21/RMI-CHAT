# RMI Chat — User Guide

**Haramaya University**  
College of Computing and Informatics  
Introduction to Distributed Systems — Group Mini Project

**Group 2**

| # |    Name        |   ID    |
|---|----------------|---------|
| 1 | Atronos Sisay  | 0761/16 |
| 2 | Beka Girma     | 0821/16 |
| 3 | Eleni Zenebe   | 1115/16 |
| 4 | Abu Kaba       | 0558/16 |
| 5 | Muhajir Bashir | 2077/16 |

---

## ⚡ Quick Start

**Step 1 — Compile** (run once on every computer)
```
javac ChatInterface.java ClientCallback.java ChatServer.java ChatClient.java
```

**Step 2 — Start the server** (one computer only)
```
java ChatServer
```
✅ You should see: `ChatServer is ready. Waiting for clients...`  
**Keep this window open.**

**Step 3 — Join the chat** (all other computers)
```
java ChatClient 192.168.1.5
```
> Find the server IP: run `hostname -I` (Linux/Mac) or `ipconfig` (Windows)

**Step 4 — Enter your name and chat**
```
Enter your username: Atronos
Atronos> Hello everyone!
```

| Command  | Action            |
|----------|-------------------|
| `/users` | See who is online |
| `/quit`  | Leave the chat    |

---

## On the same computer? (for testing)
Open separate terminals and run:
```
java ChatClient
```
No IP needed — defaults to `localhost`.

---

## Example Session

```
Enter your username: Atronos
Connected to chat server at 192.168.1.5:1099
------------------------------------------
Atronos> Hello everyone!

[14:05:10] Beka: Hi Atronos!

[14:05:20] Eleni: Good morning all!

Atronos> /users
--- Connected users ---
Atronos
Beka
Eleni
Abu
Muhajir
----------------------
Atronos> /quit
Disconnected. Goodbye!
```
