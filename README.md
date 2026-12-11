# ConnectX

**ConnectX** is a Java 21 desktop chat application built around TCP sockets, Swing, and SQLite.

## Features

- Sign-up and sign-in with salted PBKDF2 password hashes
- Direct messages, online presence, and named group chats
- Stored chat history, including messages sent while a user is offline
- Direct file sharing up to 8 MB
- Dark desktop UI with screenshots and architecture diagrams in `docs/`

## Requirements

- Java 21 JDK
- Maven 3.9+
- A desktop session to run the Swing client

Build the executable shaded JAR from the project folder:

```sh
mvn package
```

## Run locally

Start the server and leave its terminal open:

```sh
java -jar target/connectx-1.0.0-shaded.jar server 5056
```

In another terminal, launch a client:

```sh
java -jar target/connectx-1.0.0-shaded.jar 127.0.0.1 5056
```

Open a second client and create a different account to try messaging.

## Connect over a private LAN

See [LAN-SETUP.md](LAN-SETUP.md). The server defaults to localhost. For a trusted local network, bind to `0.0.0.0`, allow TCP 5158 on the Private firewall profile, and have clients connect to the server computer's LAN IPv4 address. Do not expose the port to the public internet.

The app uses unencrypted TCP. Use it only for learning and non-sensitive chats on a network you trust.

## Project structure

```text
src/main/java/edu/connectx/  Java client and server
scripts/                     Windows, Linux, and LAN launchers
docs/                        Architecture notes and UI preview pictures
data/                        Runtime SQLite database (created on first run)
```

The SQLite database is created at `data/connectx.db` relative to the server's working directory. Stop the server with Ctrl+C.
