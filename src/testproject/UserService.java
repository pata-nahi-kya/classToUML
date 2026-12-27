package testproject;

import java.util.ArrayList;
import java.util.List;

public class UserService extends Service {

    private UserRepository userRepository = new UserRepository();

    private List<User> users = new ArrayList<>();

    public void register(String name, int age) {

        User user = new User(name, age);

        users.add(user);

        userRepository.save(user);

        Logger.log("Registered");

    }

    public void login(String username) {
        User user;

        validate(username);

        Logger.log(username);

    }

    private void validate(String username) {
        User user;

        System.out.println(username);

    }

}