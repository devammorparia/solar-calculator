import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        String json = Files.readString(Path.of("src/test/resources/sample-response.json"));
        PvWattsResponse r = new Gson().fromJson(json, PvWattsResponse.class);
        System.out.println(r.outputs.ac_monthly.length);
        System.out.println(r.outputs.ac_annual);
    }
}