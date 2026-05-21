# Haramaya University
## College of Computing and Informatics
### Introduction to Distributed Systems
#### Group Mini Project — Java RMI (Remote Method Invocation)

---

## Group 2 Members

| # |    Name        |   ID    |
|---|----------------|---------|
| 1 | Atronos Sisay  | 0761/16 |
| 2 | Beka Girma     | 0821/16 |
| 3 | Eleni Zenebe   | 1115/16 |
| 4 | Abu Kaba       | 0558/16 |
| 5 | Muhajir Bashir | 2077/16 |
---

## Project Title
**Multi-User Chat System using Java RMI**

---

## Project Description

RMI (Remote Method Invocation) is used to build distributed applications in Java.
It allows one program to communicate with another program running on a different system.
It is an API that provides a way to create distributed applications in Java.
It allows an object to call methods on another object running in a different JVM.

RMI enables communication between applications using two main components:
**stub** and **skeleton**, which help in sending and receiving data between systems.

---

## RMI Application Areas

- Distributed banking systems
- Remote database access systems
- Multi-user chat applications
- Remote device control
- Remote educational systems
- Distributed logging and auditing systems

---

## Task

> Write a Java program that will enable multiple client-side users to communicate
> with one another through a chat system once the server has been started.

---

## Project Files

|         File          |         Description                                      |
|-----------------------|----------------------------------------------------------|
| `ChatInterface.java`  | Remote interface — methods clients call on the server    |
| `ClientCallback.java` | Callback interface — server pushes messages to clients   |
| `ChatServer.java`     | Server — manages clients and broadcasts messages         |
| `ChatClient.java`     | Client — connects, sends and receives messages           |
| `TestChat.java`       | Automated test — simulates all 5 group members chatting  |
| `USER_GUIDE.md`       | Quick start guide for running the chat system            |

---

## Submission

- **Submission Date:** May 23, 2026
- **Submitted To : Email:** firomsakebede2005@gmail.com