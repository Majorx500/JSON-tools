package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

/**
 * Bazowa klasa dekoratorów porównywania dokumentów JSON.
 * Przechowuje opakowany obiekt {@link Comparator} i domyślnie przekazuje
 * do niego porównanie; klasy pochodne mogą rozszerzyć to zachowanie.
 */
public abstract class JsonCompareDecorator implements Comparator {
    /** Opakowany obiekt, do którego delegowane jest porównanie. */
    protected final Comparator wrapper;

    /**
     * Tworzy dekorator opakowujący podany obiekt porównujący.
     *
     * @param wrapper opakowywany obiekt porównujący
     */
    protected JsonCompareDecorator(Comparator wrapper) {
        this.wrapper = wrapper;
    }

    /**
     * Przekazuje porównanie do opakowanego obiektu.
     *
     * @param json1 pierwszy dokument JSON
     * @param json2 drugi dokument JSON
     * @return lista różnic zwrócona przez opakowany obiekt
     * @throws JsonProcessingException jeśli któryś z dokumentów nie jest poprawnym JSON-em
     */
    @Override
    public List<String> compare(String json1, String json2) throws JsonProcessingException {
        return wrapper.compare(json1, json2);
    }
}