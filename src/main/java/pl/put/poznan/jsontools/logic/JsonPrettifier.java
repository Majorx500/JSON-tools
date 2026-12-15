package pl.put.poznan.jsontools.logic;

import pl.put.poznan.jsontools.logic.JsonToolsDecorator;
import pl.put.poznan.jsontools.logic.Transformer;

import java.util.HashSet;
import java.util.List;

public class JsonPrettifier extends JsonToolsDecorator {

    private final String indentUnit;
    private String input;
    private int pos;
    private StringBuilder out;

    public JsonPrettifier(Transformer tr) {
        this(tr,"  ");
    }

    public JsonPrettifier(Transformer tr, String indent) {
        super(tr);
        this.indentUnit = indent;
    }

    public String prettify(String minifiedJson) {
        if (minifiedJson == null || minifiedJson.isBlank()) {
            throw new IllegalArgumentException("Wejściowy ciąg JSON nie może być pusty.");
        }

        this.input = minifiedJson;
        this.pos = 0;
        this.out = new StringBuilder();

        skipWhitespace();
        parseValue();
        skipWhitespace();

        if (pos < input.length()) {
            throw error("Nieoczekiwane znaki po zakończeniu struktury JSON");
        }

        return out.toString();
    }

    private void parseValue() {
        skipWhitespace();
        if (pos >= input.length()) {
            throw error("Nieoczekiwany koniec danych podczas oczekiwania na wartość");
        }
        throw error("Nieobsługiwany typ wartości na pozycji " + pos);
    }

    private void skipWhitespace() {
        while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
            pos++;
        }
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " (pozycja: " + pos + ")");
    }
}