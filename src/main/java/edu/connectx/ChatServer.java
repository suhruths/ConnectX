package edu.connectx;

import java.net.*;
import java.io.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

final class ChatServer {
    private final int port; private final InetAddress bind; private final ChatStore store;
    private final Map<String,ClientHandler> online=new ConcurrentHashMap<>();
    private final ExecutorService clients=Executors.newCachedThreadPool(r->{Thread t=new Thread(r,"connectx-client");t.setDaemon(true);return t;});
    ChatServer(int port,InetAddress bind)throws Exception{this.port=port;this.bind=bind;store=new ChatStore();}
    void start()throws IOException{try(ServerSocket server=new ServerSocket(port,64,bind)){System.out.println("ConnectX TCP server listening on "+bind.getHostAddress()+":"+port+" (Ctrl+C to stop)");while(true)clients.submit(new ClientHandler(server.accept()));}}
    private void broadcastPresence(){Map<String,Object>e=event("presence");e.put("users",new ArrayList<>(online.keySet()));online.values().forEach(h->h.send(e));}
    private static Map<String,Object> event(String type){Map<String,Object>m=new LinkedHashMap<>();m.put("event",type);return m;}
    private final class ClientHandler implements Runnable {
        final Socket socket; PrintWriter out; String username;
        ClientHandler(Socket socket){this.socket=socket;}
        synchronized void send(Map<String,Object>m){if(out!=null){out.println(Json.write(m));out.flush();}}
        @Override public void run(){try(Socket client=socket;BufferedReader in=new BufferedReader(new InputStreamReader(client.getInputStream()));){out=new PrintWriter(new OutputStreamWriter(client.getOutputStream()),true);String line;while((line=in.readLine())!=null){try{handle(Json.read(line));}catch(Exception e){reply(false,"Request failed: "+e.getMessage());}}}catch(Exception ignored){}finally{if(username!=null){online.remove(username,this);broadcastPresence();}}}
        void handle(Map<String,Object>m)throws Exception{String action=str(m,"action");switch(action){
            case "register"->{String u=validUser(str(m,"username"));String p=str(m,"password");if(p.length()<8){reply(false,"Use a password with at least 8 characters.");return;}reply(store.register(u,PasswordHash.create(p)),"Username created. You can sign in now.");}
            case "login"->{String u=validUser(str(m,"username"));String hash=store.hashFor(u);if(hash==null||!PasswordHash.verify(str(m,"password"),hash)){reply(false,"Username or password is incorrect.");return;}if(online.putIfAbsent(u,this)!=null){reply(false,"That account is already connected.");return;}username=u;Map<String,Object>r=event("login");r.put("ok",true);r.put("username",u);r.put("users",store.users());r.put("online",new ArrayList<>(online.keySet()));r.put("groups",store.groupsFor(u));send(r);broadcastPresence();}
            case "message"->{requireLogin();String to=str(m,"to");if(store.hashFor(to)==null){reply(false,"That username does not exist.");return;}String body=str(m,"body");if(body.isBlank())return;store.message("direct",username,to,null,body);Map<String,Object>e=event("message");e.put("kind","direct");e.put("from",username);e.put("to",to);e.put("body",body);e.put("time",java.time.LocalDateTime.now().toString());ClientHandler recipient=online.get(to);e.put("delivery",recipient!=null?"sent":"stored_offline");if(recipient!=null)recipient.send(e);send(e);}
            case "group_create"->{requireLogin();String g=cleanGroup(str(m,"group"));store.createGroup(g,username);Map<String,Object>e=event("groups");e.put("groups",store.groupsFor(username));send(e);}
            case "group_join"->{requireLogin();String g=str(m,"group");if(!store.groupExists(g)){reply(false,"Group not found.");return;}store.joinGroup(g,username);Map<String,Object>e=event("groups");e.put("groups",store.groupsFor(username));send(e);}
            case "group_message"->{requireLogin();String g=str(m,"group"),body=str(m,"body");if(!store.isMember(g,username)){reply(false,"Join the group before sending messages.");return;}if(body.isBlank())return;store.message("group",username,null,g,body);Map<String,Object>e=event("message");e.put("kind","group");e.put("from",username);e.put("group",g);e.put("body",body);e.put("time",java.time.LocalDateTime.now().toString());for(String member:store.members(g)){ClientHandler h=online.get(member);if(h!=null)h.send(e);}}
            case "history"->{requireLogin();String kind=str(m,"kind"),peer=str(m,"peer");if(kind.equals("group")&&!store.isMember(peer,username)){reply(false,"Join this group to view its messages.");return;}Map<String,Object>e=event("history");e.put("kind",kind);e.put("peer",peer);e.put("messages",store.history(kind,username,peer,peer));send(e);}
            case "file"->{requireLogin();String to=str(m,"to"),name=safeName(str(m,"name")),data=str(m,"data");byte[] bytes=Base64.getDecoder().decode(data);if(bytes.length>8*1024*1024){reply(false,"Files are limited to 8 MB.");return;}if(store.hashFor(to)==null){reply(false,"That username does not exist.");return;}store.fileMessage(username,to,name,bytes);Map<String,Object>e=event("file");e.put("kind","direct");e.put("from",username);e.put("to",to);e.put("name",name);e.put("data",data);e.put("time",java.time.LocalDateTime.now().toString());ClientHandler recipient=online.get(to);e.put("delivery",recipient!=null?"sent":"stored_offline");if(recipient!=null)recipient.send(e);send(e);}
            default->reply(false,"Unknown action.");}}
        void requireLogin(){if(username==null)throw new IllegalStateException("Sign in first.");}
        void reply(boolean ok,String message){Map<String,Object>r=event("result");r.put("ok",ok);r.put("message",message);send(r);}
    }
    private static String str(Map<String,Object>m,String k){Object v=m.get(k);return v==null?"":String.valueOf(v);}
    private static String validUser(String s){String u=s.trim().toLowerCase(Locale.ROOT);if(!u.matches("[a-z0-9_]{3,20}"))throw new IllegalArgumentException("Username must be 3–20 letters, numbers, or underscores.");return u;}
    private static String cleanGroup(String s){String g=s.trim();if(!g.matches("[A-Za-z0-9 _-]{3,32}"))throw new IllegalArgumentException("Group names must be 3–32 letters, numbers, spaces, _ or -.");return g;}
    private static String safeName(String s){String n=Path.of(s).getFileName().toString().replaceAll("[^A-Za-z0-9._ -]","_");if(n.length()>100)n=n.substring(n.length()-100);return n;}
}
