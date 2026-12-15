package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Treść żądania porównania dwóch dokumentów JSON.
 * Dokumenty w polach {@code json1} i {@code json2} mogą być podane jako napis
 * z tekstem JSON albo bezpośrednio jako wartość JSON; w obu przypadkach są
 * przechowywane jako tekst.
 */
public class CompareRequest {
    private static final ObjectMapper mapper = new ObjectMapper();

    private String json1;
    private String json2;

    /**
     * Ustawia pierwszy dokument JSON.
     *
     * @param json1 pierwszy dokument: napis z tekstem JSON albo wartość JSON
     * @throws IllegalArgumentException jeśli wartości nie da się zapisać jako JSON
     */
    public void setJson1(Object json1){
        this.json1 = toJsonString(json1);
    }

    /**
     * Ustawia drugi dokument JSON.
     *
     * @param json2 drugi dokument: napis z tekstem JSON albo wartość JSON
     * @throws IllegalArgumentException jeśli wartości nie da się zapisać jako JSON
     */
    public void setJson2(Object json2){
        this.json2 = toJsonString(json2);
    }

    /**
     * Zwraca pierwszy dokument JSON.
     *
     * @return pierwszy dokument JSON w postaci tekstu
     */
    public String getJson1(){
        return json1;
    }

    /**
     * Zwraca drugi dokument JSON.
     *
     * @return drugi dokument JSON w postaci tekstu
     */
    public String getJson2(){
        return json2;
    }

    /**
     * Funkcja pomocnicza zamieniająca wartość z żądania na tekst JSON.
     * Napisy są zwracane bez zmian, a pozostałe wartości są serializowane do JSON.
     *
     * @param value wartość pola z żądania
     * @return tekst JSON albo {@code null}, jeśli wartość jest nullem
     * @throws IllegalArgumentException jeśli wartości nie da się zapisać jako JSON
     */
    private static String toJsonString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof JsonNode) {
            JsonNode node = (JsonNode) value;
            return node.isTextual() ? node.asText() : node.toString();
        }
        if (value instanceof String) {
            return (String) value;
        }
        try {
            return mapper.writeValueAsString(value);
        }
        catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Niepoprawny format JSON", e);
        }
    }
}
