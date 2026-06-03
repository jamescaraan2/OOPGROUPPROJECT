import java.io.*;

public class journaldata {

    private static final String FILE = "journal.txt";

    public static void saveEntry(String text) {
        try (FileWriter fw = new FileWriter(FILE, true)) {
            fw.write(text + "\n---\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String loadEntries() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE))) {
            String line;
            StringBuilder sb = new StringBuilder();

            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }

            return sb.toString();

        } catch (Exception e) {
            return "No journal entries yet.";
        }
    }
}
