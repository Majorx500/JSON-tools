package pl.put.poznan.jsontools.rest;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.put.poznan.jsontools.logic.*;

import java.util.List;
import java.util.Map;


/**
 * Kontroler REST udostępniający operacje na dokumentach JSON:
 * transformacje ({@code POST /transform}) oraz porównywanie
 * ({@code POST /compare}).
 */
@RestController
public class JsonToolsController {

    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

    /**
     * Przekształca dokument JSON przesłany w treści żądania.
     * Transformacje z parametru {@code transforms} są składane w łańcuch
     * dekoratorów w kolejności podania: każda kolejna opakowuje poprzednią.
     * Obsługiwane nazwy to {@code minify}, {@code prettify}, {@code include}
     * i {@code exclude}; wielkość liter nie ma znaczenia. Bez transformacji dokument
     * jest tylko sprawdzany i zwracany bez zmian.
     *
     * @param json dokument JSON do przekształcenia
     * @param transforms nazwy transformacji do wykonania, rozdzielone przecinkami
     * @param includes klucze, które mają pozostać w dokumencie (dla {@code include})
     * @param excludes klucze, które mają zostać usunięte (dla {@code exclude})
     * @return odpowiedź 200 z przekształconym dokumentem albo 400 z opisem błędu,
     *         jeśli dokument jest niepoprawny lub transformacja jest nieznana
     */
    @RequestMapping(value = "/transform", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    public ResponseEntity<String> post(@RequestBody String json,
                                       @RequestParam(value = "transforms", defaultValue = "") String[] transforms,
                                        @RequestParam(value ="include", required = false) List<String> includes,
                                       @RequestParam(value = "exclude", required = false) List<String> excludes) {

        // log the parameters
        logger.info("Rozpoczeto transformacje JSON");

        logger.debug("JSON wejsciowy: {}", json);
        logger.debug("Dlugosc JSON-a wejsciowego: {}", json.length());
        logger.debug("Wybrane transformacje: {}", java.util.Arrays.toString(transforms));
        
        try {
            // perform the transformation, you should run your logic here, below is just a silly example
            Transformer transformer = new BaseJsonTools();
            for (String transform : transforms){
                logger.debug("Wykonywana transformacja: {}", transform);
                switch (transform.trim().toLowerCase()) {
                    case "minify":
                        transformer = new JsonMinifier(transformer);
                        break;
                    case "prettify":
                        transformer = new JsonPrettifier(transformer);
                        break;
                    case "include":
                        transformer = new JsonExclude(transformer,includes);
                        break;
                    case "exclude":
                        transformer = new JsonInclude(transformer,excludes);
                        break;
                    case "":
                        break;
                    default:
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(("\"error\": " +  "\"Nieznana transformacja\""));
                }

            }

            String result = transformer.transform(json);

            logger.debug("JSON wynikowy: {}", result);
            logger.debug("Dlugosc JSON-a wynikowego: {}", result.length());

            logger.info("Transformacja zakonczona");

            return ResponseEntity.ok(result);
        }
        catch (JsonProcessingException | IllegalArgumentException e){
            logger.debug("Blad podczas transformacji JSON: {}", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"Niepoprawny format JSON\"}");
        }
    }

    /**
     * Porównuje linia po linii dwa dokumenty JSON przesłane w treści żądania.
     *
     * @param request żądanie z dokumentami w polach {@code json1} i {@code json2}
     * @return odpowiedź 200 z listą numerów linii, w których dokumenty się różnią,
     *         albo 400 z opisem błędu, jeśli brakuje któregoś pola lub dokument
     *         jest niepoprawny
     */
    @RequestMapping(value = "/compare", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> compare(@RequestBody(required = false) CompareRequest request) {

        if(request == null || request.getJson1() == null || request.getJson2() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","Wymagane są pola json1 i json2"));
        }

        logger.info("Rozpoczeto porownanie dokumentow JSON");
        
        logger.debug("Pierwszy dokument JSON: {}", request.getJson1());
        logger.debug("Dlugosc pierwszego dokumentu: {}", request.getJson1().length());
        
        logger.debug("Drugi dokument JSON: {}", request.getJson2());
        logger.debug("Dlugosc drugiego dokumentu: {}", request.getJson2().length());

        // perform the transformation, you should run your logic here, below is just a silly example
        Comparator cmp = new JsonCompareLine(new JsonCompare());
        try {
            List<String> result = cmp.compare(request.getJson1(), request.getJson2());
            logger.debug("Liczba znalezionych roznic: {}", result.size());

            logger.info("Zakonczono porownywanie JSON");
            
            return ResponseEntity.ok(result);
        }
        catch (Exception e) {
            logger.debug("Blad podczas porownywania JSON: {}", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Podano niepoprawny Json"));
        }
    }
}


