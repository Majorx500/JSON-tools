package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.jsontools.logic.Transformer;

/**
 * Bazowy komponent łańcucha transformacji.
 * Nie zmienia dokumentu, tylko sprawdza jego poprawność. Stanowi najbardziej
 * wewnętrzny element, który opakowują dekoratory.
 */
public class BaseJsonTools implements Transformer {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Sprawdza poprawność dokumentu JSON i zwraca go bez zmian.
     *
     * @param json dokument JSON do sprawdzenia
     * @return ten sam dokument JSON
     * @throws IllegalArgumentException jeśli dokument jest nullem, jest pusty
     *                                  lub składa się z samych białych znaków
     * @throws JsonProcessingException jeśli dokument nie jest poprawnym JSON-em
     */
    public String transform(String json) throws JsonProcessingException {
        if(json == null || json.isBlank() ) {
            throw new IllegalArgumentException("Podano niepoprawny JSON! Podany JSON jest pusty");
        }
        mapper.readTree(json);
        return json;
    }
}
