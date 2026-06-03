import java.io.*;
import java.util.*;

public class mooddata {

    private static final String FILE = "mood.txt";

    public static void saveMood(String mood) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(mood + "\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Map<String, Integer> getMoodStats() {

        Map<String, Integer> map = new HashMap<>();
        map.put("Happy", 0);
        map.put("Neutral", 0);
        map.put("Sad", 0);
        map.put("Stressed", 0);

        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (map.containsKey(line)) {
                    map.put(line, map.get(line) + 1);
                }
            }

        } catch (Exception e) {}

        return map;
    }

    public static void clearAllMoods() {
        try {
            File file = new File(FILE);
            if (file.exists()) {
                file.delete();
                new FileWriter(FILE).close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
