# Java Chat Room

A multi-user chat application written in Java with a JavaFX client and a plain socket server.
Users can chat in a global room, create and join group chats, message each other privately,
and see who is online. Chat history is saved to disk and restored when the server restarts.

## Features

- **Global chat**: every user joins the `Global` group on connect.
- **Group chats**: create new public groups and switch between them from the drop-down.
- **Private messages (DMs)**: click a user in the online list to open a one-on-one chat.
- **Online user list**: updates live as users connect and disconnect.
- **Chat history**: when you open a group or DM, its earlier messages are sent to you.
- **Persistence**: groups, members and messages are saved to `chatdata.txt` when the server shuts down
  and loaded again on the next start.


## Running

1. **Start the server.** Run `Server.ServerLauncher` from your IDE (IntelliJ IDEA: right-click → *Run*).
   It listens on port `12345`. (May update this later so youu can change this)

2. **Start one or more clients:**

   ```powershell
   .\mvnw.cmd clean javafx:run
   ```

   On macOS/Linux use `./mvnw clean javafx:run`. You can also run `com.example._labchat.Launcher` from the IDE.

3. In the client window, enter a username and click connect. The client connects to `localhost:12345`.

To try it out, start several clients with different usernames.

## Protocol

The client and server exchange plain text lines in the form `TYPE;data`.

**Client → server**

| Command | Format | Description |
|---|---|---|
| Login | `<username>` | First line sent after connecting |
| `MSG` | `MSG;<group>;<text>` | Send a message to a group |
| `CREATE_GROUP` | `CREATE_GROUP;<name>` | Create a new public group |
| `JOIN_GROUP` | `JOIN_GROUP;<name>` | Switch to a group and receive its history |
| `DM_CREATE` | `DM_CREATE;<user>` | Open a private chat with a user |
| `DM` | `DM;<user>;<text>` | Send a private message |

**Server → client**

| Message | Format | Description |
|---|---|---|
| `MSG` | `MSG;<group>;<sender>: <text>` | A group message (or history line) |
| `GROUP` | `GROUP;<name>` | A public group exists / was created |
| `ONLINE` | `ONLINE;<user>` | A user is online |
| `OFFLINE` | `OFFLINE;<user>` | A user went offline |
| `DM_OPEN` | `DM_OPEN;<user>` | A private chat is ready |
| `DM` | `DM;<partner>;<sender>: <text>` | A private message (or history line) |
| `ERROR` | `ERROR;<reason>` | Something went wrong |

## Data storage

Chat data is written to `chatdata.txt` in the server's working directory when the server stops
(through a shutdown hook). It is first written to `chatdata.tmp` and then moved over the real file,
so a crash during saving does not destroy the previous data.
File format:

```
GROUP;<name>;public|private
MEMBER;<username>
LOG;<sender>: <text>
```

Private conversations are stored as private groups named `userA|userB` (sorted alphabetically).

## Notes

- The server address is hard-coded to `localhost:12345` in `AppController` and `ServerLauncher`.
- Group names cannot contain `;`, since it is the protocol separator.
- Data is only saved on a normal server shutdown; if the process is killed forcefully, messages since the last start are lost.
