package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

/**
 * Wspólny interfejs transformacji dokumentu JSON.
 * Implementują go komponent bazowy {@link BaseJsonTools} oraz dekoratory
 * dziedziczące po {@link JsonToolsDecorator}, dzięki czemu transformacje
 * można składać w łańcuch.
 */
public interface Transformer {

    /**
     * Przekształca dokument JSON.
     *
     * @param json dokument JSON do przekształcenia
     * @return przekształcony dokument JSON
     * @throws JsonProcessingException jeśli dokument nie jest poprawnym JSON-em
     */
    public String transform(String json) throws JsonProcessingException;
}
