# Socket Chat Application

A lightweight, multi-client desktop chat application built with **Java Sockets (TCP/IP)** and **Java Swing**. This project implements a classic client-server architecture enabling real-time global broadcasting and isolated private messaging across multiple concurrent user sessions.

---

## 🚀 Features

* **Multi-Client Architecture:** Handles multiple asynchronous client connections simultaneously using server-side multithreading.
* **Dynamic User Directory:** Live-updating active user list panel synchronizes globally whenever a client joins or disconnects.
* **Global Broadcast:** Send real-time messages instantly to all active members in the chatroom.
* **Targeted Private Messaging:** Secure peer-to-peer messaging by selecting a specific user from the active directory.
* **Clean GUI UI:** Built using standard Java Swing layouts for low-latency desktop rendering.

---

## 📸 Application Scenarios

Below are real-world communication flows demonstrating the system's operational capabilities:

### Scenario 1: Team Global Broadcast
*When no specific user is selected, messages are safely routed to every open client terminal on the network.*

### Scenario 2: Peer-to-Peer Private Messaging
*Selecting an active client from the sidebar creates an isolated data stream between the sender and receiver. External active sessions remain completely unaffected.*

![Global Broadcast Screenshot](examplechat.png) 

## 🛠️ Tech Stack & Architecture
- **Language:** Java (JDK 19+)
- **Build Tool:** Maven
- **Networking:** `java.net.ServerSocket`, `java.net.Socket`
- **Concurrency:** Thread-per-client pool implementation (`java.lang.Thread`)
- **GUI Engine:** Java Swing (`javax.swing.*`) & AWT

## 📦 Getting Started
### Prerequisites
- Java Development Kit (JDK) 19 or higher installed
- Apache Maven installed and configured in your system path

### Installation & Compilation
1. Clone the repository:
```bash
git clone [https://github.com/SoheibKaddouri/socket-chat-app.git](https://github.com/SoheibKaddouri/socket-chat-app.git)
cd socket-chat-app
```
2. Clear previous build target footprints and compile the binaries:
```bash
mvn clean compile
```

### Execution
#### Spin up the Central Server:
```bash
mvn exec:java -Dexec.mainClass="com.dev.chatapp.Server"
```
#### Launch Client Instances:
Open separate terminal windows or tabs for each unique user session you wish to launch, then run:
```bash
mvn exec:java -Dexec.mainClass="com.dev.chatapp.Client"
```

## 🔧 Protocol Specifications
The server parses custom network flags arriving over the socket stream to safely isolate actions:
- `/exit`: Cleanly unbinds client threads, safely dumps the socket pipelines, and removes handles from the active server lists.
- `/pm <username> <message>`: Instructs the inner `ClientHandler` thread class to switch from a global iteration loop to a targeted map lookup (`clients.get(recipient)`), routing payload deliveries securely.