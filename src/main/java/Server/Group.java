package Server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Group {

    private final String name;
    private final Set<String> members = ConcurrentHashMap.newKeySet();
    private boolean isPrivate;

    private final List<String> logs = new ArrayList<>();

    Group(String name){
        this.name = name;
        this.isPrivate = false;
    }

    void addMember(String name){
        members.add(name);
        IO.println(this.name + ": added new member: " + name );
    }

    void removeMember(String name){
        members.remove(name);
        IO.println(this.name + ": removed member: " + name );
    }

    void setPrivate(){
        if(isPrivate==false){
            this.isPrivate=true;
        }
        else this.isPrivate=false;
    }

    boolean isPrivate(){
        return this.isPrivate;
    }



    String getName(){
        return this.name;
    }

    public boolean hasMember(String user) {
        return members.contains(user);
    }

    public Set<String> getMembers() {
        return Collections.unmodifiableSet(members);
    }



    synchronized void updateLogs(String msg){
        logs.add(msg);
    }

    List<String> getLogs(){
        return logs;
    }
}
