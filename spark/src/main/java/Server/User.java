package Server;
import org.eclipse.jetty.websocket.api.Session;

import java.io.IOException;

public class User {
    private Session session;
    private String name;
    private Integer wins;
    private Match match;

    public User(Session session, UserDto userDto) {
        this.session = session;
        this.name = userDto.name;
        this.wins = userDto.wins;
        this.match = null;
    }

    // Check that user has match & move is valid before doing this
    public void throwMove(String move) throws IOException {
        match.userThrows(name, move);
    }

    public void sendEmote(String emote) throws IOException {
        match.userEmotes(name, emote);
    }

    // All getters
    public Session getSession() {
        return session;
    }

    public String getName() {
        return name;
    }

    public Integer getWins() {
        return wins;
    }

    public Match getMatch() {
        return match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

    public void delete() {
        this.session = null;
        this.name = null;
        this.wins = null;
        if(match != null) {
            match.delete();
        }
        this.match = null;
    }

    @Override
    public String toString() {
        return "User{" +
                "session=" + session +
                ", name='" + name + '\'' +
                ", wins=" + wins +
                ", match=" + match +
                '}';
    }
}
