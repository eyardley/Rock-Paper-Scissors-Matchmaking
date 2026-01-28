package Server;
import com.google.gson.Gson;
import com.mongodb.DBCursor;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoCollection;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import com.mongodb.client.MongoCursor;
import org.bson.types.ObjectId;

import java.util.*;
import java.util.stream.Collectors;

import static com.mongodb.client.model.Filters.eq;

public class UserDao {

    private static UserDao instance;

    private MongoCollection<Document> usersCollection;

    public static UserDao getInstance() {
        if(instance == null) {
            instance = new UserDao();
        }

        return instance;
    }
    //conn DB
    private UserDao() {
        // open connection
        MongoClient mongoClient = new MongoClient("localhost", 27017);
        // get database
        MongoDatabase database = mongoClient.getDatabase("RPS");
        // get collection
        usersCollection = database.getCollection("UserCollection");

    }

    public UserDto createUser(String userName) {
        try {
            Document toAdd = new Document();
            toAdd.append("userName", userName);
            toAdd.append("wins", 0);
            this.usersCollection.insertOne(toAdd);
            //feedback?
            return docToUserDTO(toAdd);
        }
        catch (Exception e){
            System.out.println("Error in createUser");
            ResponseDto rspd = new ResponseDto("504", getUser(userName)._id,
                    "Error in createUser");
            e.printStackTrace();
            // feedback?
            Gson gson = new Gson();
            String json = gson.toJson(rspd);
            return null;
        }
    }

    public boolean userExists(String userName) {
            if (getUser(userName) != null) {
                return true;
            }
            else {
                return false;
            }
    }

    public UserDto getUser(String userName) {
        try {

            Document findUser = this.usersCollection.find(eq("userName", userName)).first();

            return docToUserDTO(findUser);
        }
        catch (Exception e){
            System.out.println("Error in getUser");
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<UserDto> getHighScores() {
        List<UserDto> dtoArrayList = new ArrayList<>();
        ArrayList<Document> retrHigh = this.usersCollection.find().into(new ArrayList<Document>());
        for (Document d : retrHigh) {
            dtoArrayList.add(new UserDto(d.get("_id").toString(), d.getString("userName"), d.getInteger("wins")));
        }
        // planed to use DB command
        Collections.sort(dtoArrayList, new Comparator<UserDto>() {

            @Override
            public int compare(final UserDto user1, final UserDto user2) {
                int c;
                c = user2.getWins().compareTo(user1.getWins());
                return c;
            }
        });

        ArrayList<UserDto> top5List = (ArrayList<UserDto>) dtoArrayList
                .stream()
                .limit(5) // this gives you 5 digits in width
                .collect(Collectors.toList());

    return top5List;
    }



    private UserDto docToUserDTO(Document d){
        if(d == null){
            return null;
        }
        else {
            return new UserDto(d.get("_id").toString(), d.get("userName").toString(), d.getInteger("wins"));
        }
    }

    public Boolean incrementWins(String userName){
        // TODO: find user with userName and give one more win
        UserDto userDto = getUser(userName);
        Integer wins = getWins(userName);
        // if it exist
        if(userExists(userName)){
            wins++;
            usersCollection.updateOne(Filters.eq("userName", userName), Updates.set("wins", wins));
            return true;
        }

        // if not exit, return error
        else {
            System.err.println("increment wins fail");
            return false;
        }
    }

    public int getWins(String userName) {
        return getUser(userName).wins;
    }
}

