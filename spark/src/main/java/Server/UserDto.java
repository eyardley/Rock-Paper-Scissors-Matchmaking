package Server;
import org.bson.Document;

public class UserDto {
    public final String name;
    public final Integer wins;
    public final String _id;

    public UserDto(String _id, String name, Integer wins) {
        this._id = _id;
        this.name = name;
        this.wins = wins;
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "_id='" + _id + '\'' +
                "name='" + name + '\'' +
                ", wins=" + wins +
                '}';
    }

    public Integer getWins() {
        return wins;
    }
}
