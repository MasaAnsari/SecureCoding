package finalcodes;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;

public final class FuzzingTestTemplate {

    private FuzzingTestTemplate() {
}

    public static void fuzzerTestOneInput(FuzzedDataProvider data) {

        ShipTrackEngine engine = new ShipTrackEngine();

        String username = data.consumeString(20);
        String password = data.consumeString(20);

        try {

            engine.login(username, password);

        } catch (Exception e) {
            System.out.println("Operation failed.");
        }
    }
}
