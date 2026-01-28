package Server;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.eclipse.jetty.websocket.api.annotations.*;
import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListSet;


@WebSocket
public class WebSocketServer {
    static Map<Session, User> userMap = new ConcurrentHashMap<Session, User>();
    private static Queue<User> matchQueue = new ConcurrentLinkedQueue<>();
    private static Map<Session, Session> sessionSet = new ConcurrentHashMap<Session, Session>();
    protected static Gson gson = new GsonBuilder().create();

    public static void broadcast(MessageDto freshUserData) {
            sessionSet.keySet().stream().filter(Session::isOpen).forEach(session -> {
            try {
                session.getRemote().sendString(gson.toJson(freshUserData));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @OnWebSocketConnect
    public void connect(Session s) throws IOException {
        sessionSet.put(s, s);
        s.getRemote().sendString(gson.toJson(new MessageDto("NewUser", Integer.toString(userMap.size()))));
        System.out.println("Session connected."); // DEBUG
    }

    @OnWebSocketClose
    public void close(Session s, int statusCode, String reason) throws IOException {
        // Clean up the session
        User u = userMap.get(s);
        if(u != null) {
            // Check if currently in a match & clean up match
            if(u.getMatch() != null){
                u.getMatch().userLeaves(u);
            }
            else {
                // if not in a match they may be in the queue, so check for that
                matchQueue.remove(u);
            }
            u.delete();
        }
        sessionSet.remove(s);
        broadcast(new MessageDto("NewUser", Integer.toString(userMap.size())));
        // Remove from userMap
        userMap.remove(s);
        System.out.println("Removed session " + s + " from userMap. Code: " + statusCode + " Reason: " + reason);
    }

    @OnWebSocketMessage
    public void message(Session s, String message) throws IOException{
        // this is where we have our string statement stuff
        System.out.println(message); // DEBUG

        /*
        *  I added a message dto so we can associate message types with the message data.
        *  This is so we can switch on the type of message, and then pass the data to
        *  the appropriate method for processing. If anyone has another way to do this,
        *  I am open to suggestions
        */
        MessageDto messageDto = gson.fromJson(message, MessageDto.class);

        switch (messageDto.type) {
            case "Login":
                processLogin(s, messageDto.data);
                break;
            case "Throw":
                processThrow(s, messageDto.data);
                break;
            case "Emote":
                processEmote(s, messageDto.data);
                break;
            case "Rematch":
                processRematch(s);
                break;
            case "NewMatch":
                processNewMatch(s);
                break;
            case "Logout":
                processLogout(s);
                break;
            case "Error":
                // TODO: Do we want any real "error handling" here?
                System.out.println("ERROR RECEIVED: " + messageDto.data);
                break;
        }
    }

    @OnWebSocketError
    public void error(Session s, Throwable cause) throws IOException {
        // Clean up the session
        User u = userMap.get(s);
        // Check if currently in a match & clean up match
        if(u != null) {
            if(u.getMatch() != null){
                u.getMatch().userLeaves(u);
            }
            u.delete();
        }

        // Remove from userMap
        sessionSet.remove(s);
        broadcast(new MessageDto("NewUser", Integer.toString(userMap.size())));

        userMap.remove(s);
        System.out.println("ERROR: Removed session " + s + " from userMap. Reason: " + cause);
    }

    public void processLogin(Session s, String userName) throws IOException {
        // TODO: Check if userName already has account in database
        // Check if the username is in use and if so fail login
        for(User u : userMap.values()){
            if (u != null && u.getName().equals(userName)){
                s.getRemote().sendString(
                        gson.toJson(new MessageDto("LoginFailure", "Username already in use."))
                );
                return;
            }
        }

        // if not in use, log them in
        UserDto userDto;
        // Check whether the user is already in the database
        if(UserDao.getInstance().userExists(userName)) {
            // Get user data
            userDto = UserDao.getInstance().getUser(userName);
        }
        else {
            // Add the new user to the database
            userDto = UserDao.getInstance().createUser(userName);
        }

        // Create the user and associate it with the session
        User user = new User(s, userDto);
        userMap.put(s, user);

        int numUser = userMap.size();

        MessageDto broadcastMessage = new MessageDto("NewUser", Integer.toString(userMap.size()));
        broadcast(broadcastMessage);
        System.out.println(broadcastMessage);


        // Pass message to client that the login succeeded
        s.getRemote().sendString(gson.toJson(new MessageDto("LoginSuccessful", "")));

        // Add the user to the match-making queue
        matchMake(user);
    }

    private void matchMake(User user) throws IOException {
        matchQueue.add(user);
        if(matchQueue.size()>=2){
            User u1 = matchQueue.remove();
            User u2 = matchQueue.remove();
            Match m = new Match(u1, u2);
            u1.setMatch(m);
            u2.setMatch(m);

            MessageDto r1 = new MessageDto("MatchFound", u2.getName());
            u1.getSession().getRemote().sendString(gson.toJson(r1));

            MessageDto r2 = new MessageDto("MatchFound", u1.getName());
            u2.getSession().getRemote().sendString(gson.toJson(r2));
        }
    }

    public void processThrow(Session s, String throwString) throws IOException {
        // Try to associate session with a user & match
        User u = userMap.get(s);
        if(u == null) {
            System.out.println("ERROR: Can't throw move for Session not associated with User.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't throw: session not associated with a user"))
            );
        }
        else if (u.getMatch() == null) {
            System.out.println("ERROR: Can't throw move for User not associated with Match.");
            System.out.println(s);
            System.out.println(u);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't throw: user not associated with a match"))
            );
        }
        else if(! ((throwString.equals("Rock") || throwString.equals("Paper") || throwString.equals("Scissors"))) ){
            System.out.println("ERROR: Can't throw unidentified move.");
            System.out.println("throwString: " + throwString);
            System.out.println(s);
            System.out.println(u);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't throw: \""+throwString+"\" not a valid move."))
            );
        }
        else if(u.getMatch().isGameDone()){
            // if the game is already over
            System.out.println("ERROR: Can't throw in finished match.");
            System.out.println("throwString: " + throwString);
            System.out.println(s);
            System.out.println(u);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't throw: match is finished."))
            );
        }
        else {
            // Everything has gone right
            u.throwMove(throwString);
        }
    }



    public void processNewMatch(Session s) throws IOException {
        // Try to associate session with a user
        User u = userMap.get(s);
        if(u == null) {
            System.out.println("ERROR: Can't start new match for Session not associated with a user.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't NewMatch: session not associated with a user"))
            );
            return;
        }

        // Try to associate with a match
        if(u.getMatch() != null){
            u.getMatch().userLeaves(u);
        }

        // Add to Queue
        matchMake(u);
    }

    // TODO: make rematch functionality
    public void processRematch(Session s) throws IOException {
        User u = userMap.get(s);
        if(u == null) {
            System.out.println("ERROR: Can't rematch Session not associated with a user.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Rematch: session not associated with a user"))
            );
        }
        // THis is what happens if the opp leaves before pressing rematch, maybe we want something better?
        else if(u.getMatch() == null){
            System.out.println("ERROR: Can't rematch User not associated with a match.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Rematch: User not associated with a Match"))
            );
        }
        else{
            u.getMatch().requestRematch(u);
        }
    }


    public void processLogout(Session s) throws IOException {
        // Try to associate session with a user & match
        User u = userMap.get(s);
        if(u == null) {
            System.out.println("ERROR: Can't leave Session not associated with a user.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Leave: session not associated with a user"))
            );
        }
        else if(u.getMatch() == null){
            matchQueue.remove(u);
            userMap.remove(s);
            u.delete();
        }
        else{
            userMap.remove(s);
            u.getMatch().userLeaves(u);
            u.delete();
            System.out.println("User removed from Match.");
        }
        broadcast(new MessageDto("NewUser", Integer.toString(userMap.size())));
    }

    public void processEmote(Session s, String emote) throws IOException {
        // Try to associate session with a user & match
        User u = userMap.get(s);
        if(u == null) {
            System.out.println("ERROR: Can't process emote for Session not associated with User.");
            System.out.println(s);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Emote: session not associated with a user"))
            );
        }
        else if (u.getMatch() == null) {
            System.out.println("ERROR: Can't process emote for User not associated with Match.");
            System.out.println(s);
            System.out.println(u);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Emote: User not associated with Match"))
            );
        }
        // Likely do not need to validate emotes, but it's probably best practice
        // to ensure the data being sent to the other user is a valid emote message
        else if(! ((emote.equals("Hello!") || emote.equals("Nice!") || emote.equals("Good Game!") || emote.equals("Your Move."))) ){
            System.out.println("ERROR: Unidentified emote.");
            System.out.println("Emote: " + emote);
            System.out.println(s);
            System.out.println(u);
            s.getRemote().sendString(
                    gson.toJson(new MessageDto("Error", "Can't Emote: \""+emote+"\" not a valid emote."))
            );
        }
        else { // Everything has gone right
            u.sendEmote(emote);
        }
    }
}
