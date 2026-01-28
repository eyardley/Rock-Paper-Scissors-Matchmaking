package Server;
public class MessageDto {
    public final String type;
    public final String data;

    public MessageDto(String type, String data) {
        this.type = type;
        this.data = data;
    }

    @Override
    public String toString() {
        return "MessageDto{" +
                "type='" + type + '\'' +
                ", data='" + data + '\'' +
                '}';
    }
}
