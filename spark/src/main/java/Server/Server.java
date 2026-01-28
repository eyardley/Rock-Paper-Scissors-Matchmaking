package Server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bson.Document;
import spark.Request;
import spark.Response;

import java.util.ArrayList;
import java.util.Date;
import java.util.Set;

import static spark.Spark.*;

public class Server {

    public static void main(String[] args){
        port(42069);
        // TODO: make actually the path so that we can serve the React project
        staticFiles.externalLocation("/home/ubuntu/final-project-powerpuff-freight-trains/react/build/");

        webSocket("/ws", WebSocketServer.class);

        get("/highscore", (req, res) -> "Hello World");

        get("/getTop", (req, res) -> { // TODO: switch to /highscore and change format and top 5
            ArrayList<UserDto> dtoArrayList;
            ResponseDto resDTO;
            UserDao dao;
            String code = "OK";

            dao = UserDao.getInstance();
            dtoArrayList = dao.getHighScores();

            //resDTO get
            if (dtoArrayList.size() != 0){
                resDTO = new ResponseDto("OK", null, dtoArrayList);

            }
            else {
                resDTO = new ResponseDto("OK", null, null);
            }

            // Turn NoteDTO into ResponseDTO
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            return gson.toJson(resDTO);
        });

        get("/getUser", (req, res) -> {

            System.out.println(req.body());
            UserDto userDto;
            if(req.queryParams().contains("userName")) {
                 userDto = UserDao.getInstance().getUser(req.queryParams("userName"));
                // Turn NoteDTO into ResponseDTO
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                return gson.toJson(userDto);
            }

            // TODO:
            return "";
        });
    }

}
