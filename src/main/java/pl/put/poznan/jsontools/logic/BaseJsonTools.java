package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.jsontools.logic.Transformer;

public class BaseJsonTools implements Transformer {

    private final ObjectMapper mapper = new ObjectMapper();

    public String transform(String json) throws JsonProcessingException {
        if(json == null || json.isBlank() ) {
            throw new IllegalArgumentException("Podano niepoprawny JSON! Podany JSON jest pusty");
        }
        mapper.readTree(json);
        return json;
    }
}
