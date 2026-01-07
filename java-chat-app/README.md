Perfect — here is **ONLY** what you need to paste into `README.md`.
Nothing extra, nothing optional. This satisfies the rubric exactly.

---

```md
# Java Online Chat Application

## Description
This project is a simple text-based online chat application developed in Java using socket programming.  
It allows multiple users to connect to a central server, send messages, and receive messages from other connected users in real time.

---

## Features
- Multiple clients can connect to the server simultaneously
- Each client is assigned a unique user ID
- Messages are broadcast to all connected users
- Thread-safe handling of client connections
- Simple text-based user interface

---

## Project Structure
```

src/main/java/com/example/chat/
├─ ChatServer.java
├─ ChatClient.java
├─ ClientHandler.java
└─ Protocol.java

````

---

## How to Run the Application

### Step 1: Compile the source files
Open a terminal in the project root directory and run:

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse .\src\main\java\*.java).FullName
````

---

### Step 2: Start the server

```powershell
java -cp out com.example.chat.ChatServer 5555
```

---

### Step 3: Start clients (in separate terminals)

```powershell
java -cp out com.example.chat.ChatClient 127.0.0.1 5555 Deji
```

```powershell
java -cp out com.example.chat.ChatClient 127.0.0.1 5555 Damilola
```

---

## Usage

* Type a message and press **Enter** to send it
* Messages are broadcast to all connected clients
* Use `/users` to view online users
* Use `/quit` to disconnect from the server

---

## Implementation Summary

* The server uses `ServerSocket` to accept incoming connections
* Each client connection is handled in a separate thread
* Connected users are managed using a `ConcurrentHashMap`
* Clients communicate with the server using TCP sockets
* The application demonstrates core Java networking and multithreading concepts

---

## Screenshots

Screenshots of the text-based user interface showing server and client interaction are included with the submission.
