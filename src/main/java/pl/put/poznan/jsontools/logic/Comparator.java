package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

/**
 * Wspólny interfejs porównywania dwóch dokumentów JSON.
 * Implementują go {@link JsonCompare} oraz dekoratory dziedziczące
 * po {@link JsonCompareDecorator}.
 */
public interface Comparator {
    /**
     * Porównuje dwa dokumenty JSON.
     *
     * @param json1 pierwszy dokument JSON
     * @param json2 drugi dokument JSON
     * @return lista wykrytych różnic w postaci zależnej od implementacji;
     *         pusta, jeśli nie wykryto różnic
     * @throws JsonProcessingException jeśli któryś z dokumentów nie jest poprawnym JSON-em
     */
    List<String> compare(String json1, String json2) throws JsonProcessingException;
}
