package Server;
import java.io.IOException;


public class Match {
    private enum Throw {
        NONE, ROCK, PAPER, SCISSORS;
    }

    // not sure why I made this how I did, but I thought it was important/clever when I did
    // I think I was thinking about Haskell's compare function, not how Java works
    private static int compareThrows(Throw throwOne, Throw throwTwo){
        if(throwOne == throwTwo){
            return 0;
        }
        else if(throwOne == Throw.ROCK){
            return (throwTwo == Throw.SCISSORS ? 1 : -1);
        }
        else if(throwOne == Throw.PAPER){
            return (throwTwo == Throw.ROCK ? 1 : -1);
        }
        else {
            return (throwTwo == Throw.PAPER ? 1 : -1);
        }
    }

    private User u1;
    private User u2;
    private Throw t1;
    private Throw t2;
    private User rematchRequester;
    private boolean gameDone;

    public Match(User u1, User u2){
        this.u1 = u1;
        this.u2 = u2;
        this.t1 = Throw.NONE;
        this.t2 = Throw.NONE;
        this.rematchRequester = null;
        this.gameDone = false;
    }

    // make sure username & move are correct before calling
    public void userThrows(String username, String move) throws IOException{
        Throw newThrow = Throw.NONE;
        switch (move){
            case "Rock":
                newThrow = Throw.ROCK;
                break;
            case "Paper":
                newThrow = Throw.PAPER;
                break;
            case "Scissors":
                newThrow = Throw.SCISSORS;
                break;
        }

        if(username.equals(u1.getName())) {
            t1 = newThrow;
        }
        else{
            t2 = newThrow;
        }

        checkForWin();
    }

    public void userEmotes(String username, String emote) throws  IOException {
        // Send the emote message to both users in the match
        u1.getSession().getRemote().sendString(
                WebSocketServer.gson.toJson(new MessageDto("Emote", username + " : " + emote))
        );

        u2.getSession().getRemote().sendString(
                WebSocketServer.gson.toJson(new MessageDto("Emote", username + " : " + emote))
        );
    }

    public void checkForWin() throws IOException {
        if( t1 == Throw.NONE && t2 == Throw.NONE){
            // This shouldn't be possible but I guess nothing happens?
            System.out.println("Called check for win when neither have thrown, is something wrong?");
        }
        else if (t1 == Throw.NONE){
            // send message to u1 that opp has thrown and to u2 that message received
            u1.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("OppHasThrown", ""))
            );
            u2.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("WaitingOnOpp", ""))
            );
        }
        else if (t2 == Throw.NONE){
            // send message to u1 that opp has thrown and to u2 that message received
            u1.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("WaitingOnOpp", ""))
            );
            u2.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("OppHasThrown", ""))
            );
        }
        else {
            switch (compareThrows(t1,t2)) { // don't remember why I set it up with compareThrows, prob a dumb idea
                case 0:
                    u1.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Tie"))
                    );
                    u2.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Tie"))
                    );
                    break;

                case 1:
                    u1.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Win"))
                    );
                    u2.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Loss"))
                    );

                    UserDao.getInstance().incrementWins(u1.getName());
                    checkForNewHighScore(u1);
                    break;

                case -1:
                    u1.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Loss"))
                    );
                    u2.getSession().getRemote().sendString(
                            WebSocketServer.gson.toJson(new MessageDto("MatchFinished", "Win"))
                    );
                    
                    UserDao.getInstance().incrementWins(u2.getName());
                    checkForNewHighScore(u2);
                    break;
            }

            // TODO: figure out how to finish up based on NewMatch, Rematch, or Leave
            gameDone = true;
        }
    }

    public void checkForNewHighScore(User u) {
        // Assuming that the user's win count is incremented before checking for high score
        // After incrementing wins, if the user is in the list of top 5, then we broadcast that the list needs to be updated.
        // TODO: thread safety?
        if(UserDao.getInstance().getHighScores()
                .stream()
                .filter(userDto -> userDto.name.equals(u.getName()))
                .toArray()
                .length >= 1) {
            WebSocketServer.broadcast(new MessageDto("NewTop5", ""));
        }
    }

    public void delete(){
        u1.setMatch(null);
        u1 = null;
        u2.setMatch(null);
        u2 = null;
    }

    public void userLeaves(User u) throws IOException {
        if (u.getName().equals(u1.getName())){
            // Send u1 that u2 has left the game
            u2.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("OppLeft", ""))
            );
            this.delete();
        }
        else if (u.getName().equals(u2.getName())){
            // Send u1 that u2 has left the game
            u1.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("OppLeft", ""))
            );
            this.delete();
        }
        else {
            System.out.println("ERROR: Can't associate User with Match for them to leave.");
            System.out.println(u);
            System.out.println(this);
            u1.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto(
                            "Error", "Can't Leave: unable to associate User with Match for them to leave"
                    ))
            );
            u2.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto(
                            "Error", "Can't Leave: unable to associate User with Match for them to leave"
                    ))
            );
        }
    }

    public boolean isGameDone(){
        return gameDone;
    }

    public void requestRematch(User u) throws IOException {
        if(! gameDone){
            // ERROR MESSAGE games not done yet
            System.out.println("ERROR: Can't Rematch, current match not finished.");
            System.out.println(u);
            System.out.println(this);
            u.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(
                            new MessageDto("Error", "Can't Rematch: current match not finished"))
            );
        }
        else if(rematchRequester == u){
            // ERROR MESSAGE you already requested one, still waiting on opp
            System.out.println("ERROR: Can't Rematch, already request rematch.");
            System.out.println(u);
            u.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(
                            new MessageDto("Error", "Can't Rematch: already request rematch"))
            );
        }
        else if (u != u1 && u != u2){
            // ERROR MESSAGE someone who isn't in the match requested a rematch
            System.out.println("ERROR: Can't Rematch, user isn't in this requested match.");
            System.out.println(u);
            System.out.println(this);
            u.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(
                            new MessageDto("Error", "Can't Rematch: user isn't in this requested match"))
            );
        }
        else if(rematchRequester == null){
            if (u == u1){
                u2.getSession().getRemote().sendString(
                        WebSocketServer.gson.toJson(new MessageDto("OppRematch", ""))
                );
            }
            else { //u == u2
                u1.getSession().getRemote().sendString(
                        WebSocketServer.gson.toJson(new MessageDto("OppRematch", ""))
                );
            }

            rematchRequester = u;
        }
        else if(rematchRequester == u1 || rematchRequester == u2){
            gameDone = false;
            t1 = Throw.NONE;
            t2 = Throw.NONE;

            // send both users a matchfound message where the match found is just the same match
            u1.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("RematchFound", u2.getName()) )
            );
            u2.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(new MessageDto("RematchFound", u1.getName()))
            );

            // Reset rematchRequester for future rematches
            rematchRequester = null;
        }
        else {
            // ERROR MESSAGE rematchRequester already a user besides u1 or u2
            // This one is really bad, don't know how it could happen
            System.out.println("ERROR: Can't Rematch, rematch request isn't u1 or u2.");
            System.out.println(u);
            System.out.println(this);
            u.getSession().getRemote().sendString(
                    WebSocketServer.gson.toJson(
                            new MessageDto("Error", "Can't Rematch: rematch request isn't u1 or u2"))
            );
        }
    }

    @Override
    public String toString() {
        String u1name = (u1 == null) ? "null" : u1.getName();
        String u2name = (u2 == null) ? "null" : u2.getName();
        String rematchRequesterName = (rematchRequester == null) ? "null" : rematchRequester.getName();
        return "Match{" +
                "u1=" + u1name +
                ", u2=" + u2name +
                ", t1=" + t1 +
                ", t2=" + t2 +
                ", rematchRequester=" + rematchRequesterName +
                ", gameDone=" + gameDone +
                '}';
    }
}
