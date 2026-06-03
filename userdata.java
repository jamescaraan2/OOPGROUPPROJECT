import java.io.*;

public class userdata {

    private static final String FILE = "user_data.txt";

    public static void saveUser(user u, String password) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write("Name: " + u.getName() + "\n");
            fw.write("Age: " + u.getAge() + "\n");
            fw.write("Email: " + u.getEmail() + "\n");
            fw.write("Password: " + (password == null ? "" : password) + "\n");
            fw.write("---\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
