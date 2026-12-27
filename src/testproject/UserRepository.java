package testproject;

public class UserRepository implements Repository {

    @Override
    public void save(User user) {

        Logger.log("Saving");

    }

}