package helpers;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    public static Properties readConfig() {

        
        Properties cfg = new Properties();
        try (InputStream in = ConfigReader.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                System.err.println("Cannot find /config.properties on classpath. See README.");
                return null;
            }
            cfg.load(in);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return cfg;
    }
}
