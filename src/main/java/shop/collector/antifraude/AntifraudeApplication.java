package shop.collector.antifraude;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Service antifraude : analyse des changements de prix */
@SpringBootApplication
public class AntifraudeApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntifraudeApplication.class, args);
    }
}
