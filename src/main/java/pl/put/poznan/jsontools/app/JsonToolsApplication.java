package pl.put.poznan.jsontools.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * Punkt startowy aplikacji JSON tools.
 * Uruchamia aplikację Spring Boot i rejestruje kontrolery REST
 * z pakietu {@code pl.put.poznan.jsontools.rest}.
 */
@SpringBootApplication(scanBasePackages = {"pl.put.poznan.jsontools.rest"})
public class JsonToolsApplication {

    /**
     * Uruchamia aplikację.
     *
     * @param args argumenty wiersza poleceń przekazywane do Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(JsonToolsApplication.class, args);
    }
}
