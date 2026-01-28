package Server;
import java.util.Date;

public class ResponseDto {
    public final String responseCode;
    public final Object res;
    public final String _id;

    public ResponseDto(String responseCode, String _id, Object res) {
        this.responseCode = responseCode;
        this._id = _id;
        this.res = res;
    }

    @Override
    public String toString() {
        return "ResponseDTO{" +
                ", responseCode='" + responseCode + '\'' +
                ", _id='" + _id + '\'' +
                ", response='" + res + '\'' +
                '}';
    }
}
