package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Bazowa klasa dekoratorów transformacji JSON (wzorzec dekorator).
 * Przechowuje opakowaną transformację i domyślnie przekazuje do niej
 * dokument; klasy pochodne dokładają własny krok przetwarzania.
 */
public abstract class JsonToolsDecorator implements Transformer {

    /** Opakowana transformacja, do której delegowane jest przetwarzanie. */
    protected Transformer wrapper;

    /** Mapper biblioteki Jackson dostępny dla klas pochodnych. */
    protected final ObjectMapper mapper = new ObjectMapper();

    /**
     * Tworzy dekorator opakowujący podaną transformację.
     *
     * @param tr opakowywana transformacja
     */
    public JsonToolsDecorator(Transformer tr){
        this.wrapper = tr;
    }

    /**
     * Przekazuje dokument do opakowanej transformacji i zwraca jej wynik.
     *
     * @param json dokument JSON do przekształcenia
     * @return wynik opakowanej transformacji
     * @throws JsonProcessingException jeśli dokument nie jest poprawnym JSON-em
     */
    @Override
    public String transform(String json) throws JsonProcessingException{
        return wrapper.transform(json);
    }
}
