package shop.collector.antifraude;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Service antifraude : analyse des changements de prix */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AntifraudeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntifraudeApplication.class, args);
    }
}
