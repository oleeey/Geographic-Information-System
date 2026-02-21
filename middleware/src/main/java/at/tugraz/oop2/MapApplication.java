package at.tugraz.oop2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Map;
import java.util.Properties;

import static at.tugraz.oop2.utils.Utilities.isValidPort;
import static at.tugraz.oop2.utils.Utilities.throwIf;

@SpringBootApplication
public class MapApplication {

    public static String TARGET = "localhost:8020";

    public static void main(String[] args) {
        int port = 8010;

        try {
            String portAsString = System.getenv("JMAP_MIDDLEWARE_PORT");
            throwIf(portAsString.startsWith("+"), NumberFormatException::new);

            int potentialPort = Integer.parseUnsignedInt(portAsString);
            throwIf(!isValidPort(potentialPort), NumberFormatException::new);

            port = potentialPort;
        } catch (NumberFormatException | NullPointerException ignored) {}

        TARGET = System.getenv()
                .getOrDefault("JMAP_BACKEND_TARGET", "localhost:8020");

        MapLogger.middlewareStartup(port, TARGET);

        Properties props = new Properties();
        props.setProperty("server.port", String.valueOf(port));

        var app = new SpringApplication(MapApplication.class);
        app.setDefaultProperties(props);
        app.run(args);
    }
}
