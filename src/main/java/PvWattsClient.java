import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PvWattsClient {

    // NLR (formerly NREL) hosts the PVWatts v8 API; older tutorials still show developer.nrel.gov
    private static final String BASE_URL = "https://developer.nlr.gov/api/pvwatts/v8.json";

    public PvWattsResponse getEstimate(double lat, double lon, double systemKw) throws Exception {

        // Read the key from the environment so it never gets committed to the public repo
        String apiKey = System.getenv("NLR_API_KEY");
        if (apiKey == null) {
            throw new IllegalStateException("NLR_API_KEY is not set");
        }

        // Panel settings are fixed defaults to keep the input simple: south-facing (azimuth 180),
        // 20 degree tilt, fixed roof mount, standard modules, and 14% system losses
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

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // A bad key or bad coordinates comes back as a non-200 response with an explanation in the body.
        // Throwing with that message is clearer than parsing it as a normal response and failing later.
        if (response.statusCode() != 200) {
            throw new RuntimeException("API error " + response.statusCode() + ": " + response.body());
        }
        return new Gson().fromJson(response.body(), PvWattsResponse.class);
    }
}