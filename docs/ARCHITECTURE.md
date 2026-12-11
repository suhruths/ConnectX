# ConnectX architecture

## Components

```mermaid
flowchart LR
    A[Java Swing client A] <-->|TCP JSON lines| S[ConnectX Java Server\nServerSocket + client threads]
    B[Java Swing client B] <-->|TCP JSON lines| S
    C[Java Swing client C] <-->|TCP JSON lines| S
    S <-->|JDBC| D[(SQLite\nusers, groups, members, messages, files)]
```

The server uses one handler thread per connected socket and a concurrent username-to-handler map. The UI reads network messages on a background thread and applies updates on Swing's event-dispatch thread. File content is Base64-encoded in a protocol message, decoded by the server, persisted as a SQLite BLOB, and forwarded to the selected recipient.

## Sign-in and direct message flow

```mermaid
sequenceDiagram
    participant U as Swing user
    participant S as TCP server
    participant DB as SQLite
    U->>S: login(username, password)
    S->>DB: load salted password hash
    DB-->>S: PBKDF2 hash record
    S-->>U: login result + users/groups/presence
    U->>S: message(to, body)
    S->>DB: insert direct message
    S-->>U: message event
    S-->>S: route to online recipient (if connected)
    Note over S,DB: Offline messages remain available in history.
```

## Storage

- `users`: unique usernames and PBKDF2 password records.
- `groups`: group names and creator.
- `group_members`: membership links.
- `messages`: direct/group message history and timestamps.
- `file_transfers`: file metadata and payloads linked to message records.

The server uses prepared statements and enables SQLite foreign keys. The current transport is plain TCP for a classroom network demonstration and must not carry real credentials over untrusted networks.
