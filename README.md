
**What It Does**

 - **Description:** A minimal Java chat application consisting of `ChatServer.java` (server) and `Client.java` (client). The server accepts connections from clients and relays messages so multiple users can chat.

**Requirements**

 - **Java:** JDK 8+ installed and on your `PATH`.
 - **Files:** `ChatServer.java` and `Client.java` present in the same directory.

**Compile**

Run this in the project directory (PowerShell / Windows):

```powershell
javac ChatServer.java Client.java
```

**Run**

1. Start the server (default port often used in examples is `12345` — replace with the port your `ChatServer` uses if different):

```powershell
java ChatServer
```

2. Start one or more clients (in separate terminals). If `Client` accepts arguments, use `localhost` and the server port. If it prompts for input instead, run it without args and follow prompts.

Example (common patterns):

```powershell
# If client accepts host and port as args
java Client localhost 12345

# Or run and follow prompts if implemented that way
java Client
```

**Notes & Troubleshooting**

 - If `javac` or `java` commands are not found, install a JDK and add it to your `PATH`.
 - Start the `ChatServer` before connecting clients.
 - If clients cannot connect, check firewall settings and ensure the server port matches.
 - If the `Client` requires additional arguments (username, etc.), check the source of `Client.java` for the expected usage.