package Server;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class Logger {

    private static final Path FILE = Path.of("chatdata.txt");
    private static final Path TEMP = Path.of("chatdata.tmp");

    public static synchronized void save(List<Group> groups) {
        // write everything to a temp file first...
        try (BufferedWriter w = Files.newBufferedWriter(TEMP, StandardCharsets.UTF_8)) {
            for (Group g : groups) {
                w.write("GROUP;" + g.getName() + ";" + (g.isPrivate() ? "private" : "public"));
                w.newLine();
                for (String member : g.getMembers()) {
                    w.write("MEMBER;" + member);
                    w.newLine();
                }
                for (String log : g.getLogs()) {      // log = "sender;text"
                    w.write("LOG;" + log);
                    w.newLine();
                }
            }
        } catch (IOException e) {
            IO.println("Could not save chat data: " + e.getMessage());
            return;
        }
        // ...then replace the real file, so a crash mid-save can't destroy the old data
        try {
            Files.move(TEMP, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            IO.println("Could not replace chat data file: " + e.getMessage());
        }
    }

    public static List<Group> load() {
        List<Group> groups = new ArrayList<>();
        if (!Files.exists(FILE)) return groups;          // first run: nothing saved yet

        Group current = null;
        try (BufferedReader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] parts = line.split(";", 2);
                if (parts.length < 2) continue;          // skip broken lines

                switch (parts[0]) {
                    case "GROUP" -> {
                        String[] g = parts[1].split(";", 2);   // name | status
                        current = new Group(g[0]);
                        if (g.length == 2 && g[1].equals("private")) current.setPrivate();
                        groups.add(current);
                    }
                    case "MEMBER" -> { if (current != null) current.addMember(parts[1]); }
                    case "LOG"    -> { if (current != null) current.updateLogs(parts[1]); }
                }
            }
        } catch (IOException e) {
            IO.println("Could not load chat data: " + e.getMessage());
        }
        return groups;
    }
}