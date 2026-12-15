package pl.put.poznan.jsontools.rest;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.put.poznan.jsontools.logic.BaseJsonTools;
import pl.put.poznan.jsontools.logic.JsonCompare;
import pl.put.poznan.jsontools.logic.JsonTools;
import pl.put.poznan.jsontools.logic.Transformer;

import java.util.Arrays;
import java.util.Map;


@RestController
public class JsonToolsController {

    private static final Logger logger = LoggerFactory.getLogger(JsonToolsController.class);

    @RequestMapping(value = "/transform", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    public ResponseEntity<String> post(@RequestBody String json,
                                       @RequestParam(value = "transforms", defaultValue = "") String[] transforms) {

        // log the parameters
        logger.info(json);
        logger.info(Arrays.toString(transforms));
        System.out.println(Arrays.toString(transforms));
        try {
            // perform the transformation, you should run your logic here, below is just a silly example
            Transformer transformer = new BaseJsonTools();
            for (String transform : transforms){
                switch (transform.trim().toLowerCase()) {
                    case "prettify":
                        break;
                    case "":
                        break;
                    default:
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(("\"error\": " +  "\"Nieznana transformacja\""));
                }

            }

            String result = transformer.transform(json);

            return ResponseEntity.ok(result);
        }
        catch (JsonProcessingException | IllegalArgumentException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"Niepoprawny format JSON\"}");
        }
    }

    @RequestMapping(value = "/compare", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> compare(@RequestBody(required = false) CompareRequest request) {

        if(request == null || request.getJson1() == null || request.getJson2() == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error","Wymagane są pola json1 i json2"));
        }

        logger.info(request.getJson1());
        logger.info(request.getJson2());


        // perform the transformation, you should run your logic here, below is just a silly example

        JsonTools transformer = new JsonTools(request.getJson1());
        String result = transformer.getJson();
        return ResponseEntity.ok(result);
    }





}


