import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PvWattsClient {

    private static final String BASE_URL = "https://developer.nlr.gov/api/pvwatts/v8.json";

    public PvWattsResponse getEstimate(double lat, double lon, double systemKw) throws Exception {

        // STEP 1: read the key
        String apiKey = System.getenv("NLR_API_KEY");
        if (apiKey == null) {
            throw new IllegalStateException("NLR_API_KEY is not set");
        }
        
        // STEP 2: build the URL
        String url = BASE_URL
                + "?api_key=" + apiKey
                + "&lat=" + lat
                + "&lon=" + lon
                + "&system_capacity=" + systemKw
                + "&azimuth=180"
                + "&tilt=20"
                + "&array_type=1"
                + "&module_type=0"
                + "&losses=14";

        // STEP 3: send the request
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // STEP 4: check the status, then parse
        if (response.statusCode() != 200) {
            throw new RuntimeException("API error " + response.statusCode() + ": " + response.body());
        }
        return new Gson().fromJson(response.body(), PvWattsResponse.class);
    }
}