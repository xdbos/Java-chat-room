package Server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class MyServer {

    private static final Map<String, PrintWriter> online = new ConcurrentHashMap<>();
    private static final List<Group> groupList = new CopyOnWriteArrayList<>();



    public void start(final int portNumber) {
        try (ServerSocket serverSocket = new ServerSocket(portNumber)) {
            IO.println("Server started on port " + portNumber);
            groupList.add(new Group("Global"));
            while (true) {
                Socket client = serverSocket.accept();
                new Thread(() -> handleClient(client)).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleClient(Socket client) {
        String username = null;
        PrintWriter output = null;

        try (client;
             BufferedReader input = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

            output = out;
            username = input.readLine();          // first line = username
            if (username == null) return;         // left before sending a name

            synchronized (MyServer.class) {
                online.put(username, output);
                //output.println("ONLINE;" + username);

                findGroup("Global").addMember(username);
                leaveGroups("Global", username);
                for (Group g : groupList) {
                    output.println("GROUP;" + g.getName());   // send existing groups to the new client
                }
                for (String user : online.keySet()) {
                    broadcast("ONLINE;" + user);     // send everyone already online to the new client
                }

            }
            IO.println(username + " connected");
            broadcast("MSG;" + username + " is online");

            for (String line; (line = input.readLine()) != null; ) {
                String[] parts = line.split(";", 2);          // split only on the FIRST ;
                String type = parts[0];
                String data = parts.length > 1 ? parts[1] : "";

                switch(type){
                    case "MSG" -> {
                        String[] msg = data.split(";", 2);   // "server" | "hello there"
                        if (msg.length < 2) {
                            output.println("ERROR;Bad message format");
                        } else {
                            String target = msg[0];          // e.g. "server", "Global", a group name
                            String text = msg[1];
                            Group group = findGroup(target);

                            if (group != null) {
                                broadcastToGroup(group, "MSG;" + username + ": " + text);
                            }

                        }
                    }

                    case "CREATE_GROUP" -> createGroup(data.trim(), username, output);

                    case "JOIN_GROUP" -> {
                        Group group = findGroup(data);
                        if (group != null && !group.hasMember(username)) {
                            group.addMember(username);
                            leaveGroups(group.getName(), username);
                        }
                    }

                    default -> output.println("ERROR: Unknown command: " + type);
                }

                //broadcast(username + ": " + line);
            }
        } catch (IOException e) {
            // connection dropped, handled in finally
        } finally {
            if (output != null) online.remove(username);
            if (username != null) {
                IO.println(username + " disconnected");
                broadcast(username + " is offline");
                broadcast("OFFLINE;" + username);
            }
        }
    }

    private static void broadcast(String message) {
        for (PrintWriter writer : online.values()) {
            writer.println(message);
        }
    }


    private static void broadcastToGroup(Group group, String message) {
        for (String member : group.getMembers()) {
            PrintWriter writer = online.get(member);
            if (writer != null) {          // null = member is offline, skip
                writer.println(message);
            }
        }
    }

    private static synchronized void createGroup(String name, String user, PrintWriter output) {
        if (name.isEmpty()) {
            output.println("ERROR;Group name must not be empty");
            return;
        }
        if (name.contains(";")) {
            output.println("ERROR;Group name must not contain ;");
            return;
        }
        if (findGroup(name) != null) {
            output.println("ERROR;Group " + name + " already exists");
            return;
        }

        Group group = new Group(name);
        //group.addMember(user);
        groupList.add(group);

        broadcast("GROUP;" + name);
        output.println("MSG;New group created: " + name);
    }

    private static Group findGroup(String name) {
        for (Group g : groupList) {
            if (g.getName().equalsIgnoreCase(name)) return g;
        }
        return null;
    }

    private static void leaveGroups(String groupName, String user) {
        for (Group g : groupList) {
            if (!g.getName().equalsIgnoreCase(groupName) && g.hasMember(user)){
                g.removeMember(user);
            }
        }
    }

}
