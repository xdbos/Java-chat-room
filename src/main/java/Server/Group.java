package Server;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Group {

    private final String name;
    private final Set<String> members = ConcurrentHashMap.newKeySet();

    Group(String name){
        this.name = name;
    }

    void addMember(String name){
        members.add(name);
        IO.println(this.name + ": added new member: " + name );
    }

    String getName(){
        return this.name;
    }

    public boolean hasMember(String user) {
        return members.contains(user);
    }
}
