package testproject;

public class Main {

    public static void main(String[] args) {

        UserService service = new UserService();

        service.register("Rakshit", 21);

        service.login("Rakshit");

        Logger.log("Finished");
    }
}