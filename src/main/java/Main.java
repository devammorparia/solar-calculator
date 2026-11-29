public class Main {
    public static void main(String[] args) throws Exception {
        PvWattsClient client = new PvWattsClient();
        PvWattsResponse r = client.getEstimate(40.43, -86.91, 6);
        System.out.println(r.outputs.ac_annual);
    }
}