package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.put.poznan.jsontools.logic.JsonToolsDecorator;


/**
 * Dekorator formatujący dokument JSON do postaci czytelnej dla człowieka.
 * Każdy klucz obiektu i każdy element tablicy trafia do osobnej linii,
 * a kolejne poziomy zagnieżdżenia są wcinane tabulatorem. Napisy i liczby
 * są przepisywane bez zmian. Klasa korzysta z własnego parsera, który przy
 * okazji sprawdza poprawność składni dokumentu.
 * <p>
 * Stan parsowania jest przechowywany w polach obiektu, dlatego jedna
 * instancja nie może być używana równocześnie z wielu wątków.
 */
public class JsonPrettifier extends JsonToolsDecorator {
    private static final Logger logger = LoggerFactory.getLogger(JsonPrettifier.class);

    private final String indent;
    private String json;
    private int idx;
    private StringBuilder sb;

    /**
     * Tworzy dekorator formatujący z wcięciem w postaci tabulatora.
     *
     * @param tr opakowywana transformacja
     */
    public JsonPrettifier(Transformer tr) {
        super(tr);
        this.indent = "\t";
    }

    /**
     * Wykonuje opakowaną transformację, a następnie formatuje jej wynik,
     * dodając znaki nowej linii i wcięcia.
     *
     * @param minifiedJson dokument JSON do sformatowania
     * @return sformatowany dokument JSON
     * @throws IllegalArgumentException jeśli dokument jest pusty lub niepoprawny
     * @throws JsonProcessingException jeśli opakowana transformacja odrzuci dokument jako niepoprawny JSON
     */
    public String transform(String minifiedJson) throws JsonProcessingException {
        String base = super.transform(minifiedJson);
        if (base == null || base.trim().isEmpty()) {
            throw new IllegalArgumentException("Pusty JSON");
        }

        this.json = base;
        this.idx = 0;
        this.sb = new StringBuilder();

        skipSpaces();
        parseValue(0);
        skipSpaces();

        if (idx < json.length()) {
            logger.debug("Dodatkowe dane JSON od pozycji {}", idx);
            throw new IllegalArgumentException("Nieoczekiwany znak na pozycji " + idx);
        }

        return sb.toString();
    }

    /**
     * Funkcja pomocnicza przepisująca jedną wartość JSON dowolnego typu.
     * Rozpoznaje typ wartości po pierwszym znaku i wywołuje odpowiednią funkcję.
     *
     * @param level aktualny poziom zagnieżdżenia
     */
    private void parseValue(int level) {
        skipSpaces();
        if (idx >= json.length()) {
            throw new IllegalArgumentException("Koniec tekstu na pozycji " + idx);
        }

        char c = json.charAt(idx);
        if (c == '{') {
            parseObject(level);
        } else if (c == '[') {
            parseArray(level);
        } else if (c == '"') {
            parseString();
        } else if (c == 't' || c == 'f') {
            parseBoolean();
        } else if (c == 'n') {
            parseNull();
        } else if (c == '-' || Character.isDigit(c)) {
            parseNumber();
        } else {
            logger.debug("Niepoprawny znak JSON na pozycji {}", idx);
            throw new IllegalArgumentException("Błędny znak '" + c + "' na pozycji " + idx);
        }
    }

    /**
     * Funkcja pomocnicza przepisująca obiekt JSON.
     * Każdą parę klucza i wartości umieszcza w osobnej linii z wcięciem;
     * pusty obiekt zapisuje jako {@code {}}.
     *
     * @param level aktualny poziom zagnieżdżenia
     */
    private void parseObject(int level) {
        expect('{');
        sb.append('{');
        skipSpaces();

        if (currentChar() == '}') {
            expect('}');
            sb.append('}');
            return;
        }

        while (true) {
            sb.append('\n');
            appendIndent(level + 1);
            skipSpaces();

            if (currentChar() != '"') {
                throw new IllegalArgumentException("Brak klucza na pozycji " + idx);
            }
            parseString();

            skipSpaces();
            expect(':');
            sb.append(": ");

            parseValue(level + 1);
            skipSpaces();

            char next = currentChar();
            if (next == ',') {
                expect(',');
                sb.append(',');
            } else if (next == '}') {
                expect('}');
                sb.append('\n');
                appendIndent(level);
                sb.append('}');
                break;
            } else {
                throw new IllegalArgumentException("Oczekiwano ',' lub '}' na pozycji " + idx);
            }
        }
    }

    /**
     * Funkcja pomocnicza przepisująca tablicę JSON.
     * Każdy element umieszcza w osobnej linii z wcięciem;
     * pustą tablicę zapisuje jako {@code []}.
     *
     * @param level aktualny poziom zagnieżdżenia
     */
    private void parseArray(int level) {
        expect('[');
        sb.append('[');
        skipSpaces();

        if (currentChar() == ']') {
            expect(']');
            sb.append(']');
            return;
        }

        while (true) {
            sb.append('\n');
            appendIndent(level + 1);
            parseValue(level + 1);
            skipSpaces();

            char next = currentChar();
            if (next == ',') {
                expect(',');
                sb.append(',');
            } else if (next == ']') {
                expect(']');
                sb.append('\n');
                appendIndent(level);
                sb.append(']');
                break;
            } else {
                throw new IllegalArgumentException("Oczekiwano ',' lub ']' na pozycji " + idx);
            }
        }
    }

    /**
     * Funkcja pomocnicza przepisująca napis bez zmian,
     * razem z cudzysłowami i sekwencjami ucieczki.
     */
    private void parseString() {
        expect('"');
        sb.append('"');
        boolean escaped = false;

        while (idx < json.length()) {
            char c = json.charAt(idx++);
            sb.append(c);

            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return;
            } else if (c < 32) {
                throw new IllegalArgumentException("Niepoprawny znak w napisie na pozycji " + idx);
            }
        }
        throw new IllegalArgumentException("Niezamknięty napis");
    }

    /**
     * Funkcja pomocnicza przepisująca liczbę bez zmiany jej zapisu.
     * Sprawdza, czy zapis liczby jest zgodny ze składnią JSON.
     */
    private void parseNumber() {
        int start = idx;
        if (currentChar() == '-') {
            idx++;
        }
        if (idx >= json.length() || !Character.isDigit(json.charAt(idx))) {
            throw new IllegalArgumentException("Błędna liczba na pozycji " + idx);
        }
        if (json.charAt(idx) == '0') {
            idx++;
            if (idx < json.length() && Character.isDigit(json.charAt(idx))) {
                throw new IllegalArgumentException("Błędna liczba na pozycji " + idx);
            }
        } else {
            while (idx < json.length() && Character.isDigit(json.charAt(idx))) {
                idx++;
            }
        }
        if (idx < json.length() && json.charAt(idx) == '.') {
            idx++;
            if (idx >= json.length() || !Character.isDigit(json.charAt(idx))) {
                throw new IllegalArgumentException("Błędna liczba na pozycji " + idx);
            }
            while (idx < json.length() && Character.isDigit(json.charAt(idx))) {
                idx++;
            }
        }
        if (idx < json.length() && (json.charAt(idx) == 'e' || json.charAt(idx) == 'E')) {
            idx++;
            if (idx < json.length() && (json.charAt(idx) == '+' || json.charAt(idx) == '-')) {
                idx++;
            }
            if (idx >= json.length() || !Character.isDigit(json.charAt(idx))) {
                throw new IllegalArgumentException("Błędna liczba na pozycji " + idx);
            }
            while (idx < json.length() && Character.isDigit(json.charAt(idx))) {
                idx++;
            }
        }
        sb.append(json, start, idx);
    }

    /**
     * Funkcja pomocnicza przepisująca wartość {@code true} albo {@code false}.
     */
    private void parseBoolean() {
        if (json.startsWith("true", idx)) {
            idx += 4;
            sb.append("true");
        } else if (json.startsWith("false", idx)) {
            idx += 5;
            sb.append("false");
        } else {
            throw new IllegalArgumentException("Błędna wartość logiczna na pozycji " + idx);
        }
    }

    /**
     * Funkcja pomocnicza przepisująca wartość {@code null}.
     */
    private void parseNull() {
        if (json.startsWith("null", idx)) {
            idx += 4;
            sb.append("null");
        } else {
            throw new IllegalArgumentException("Oczekiwano null na pozycji " + idx);
        }
    }

    /**
     * Funkcja pomocnicza dopisująca wcięcie do wyniku.
     *
     * @param count liczba poziomów wcięcia
     */
    private void appendIndent(int count) {
        for (int i = 0; i < count; i++) {
            sb.append(indent);
        }
    }

    /**
     * Funkcja pomocnicza pomijająca białe znaki na wejściu.
     */
    private void skipSpaces() {
        while (idx < json.length() && Character.isWhitespace(json.charAt(idx))) {
            idx++;
        }
    }

    /**
     * Funkcja pomocnicza zwracająca aktualny znak wejścia.
     *
     * @return znak na aktualnej pozycji
     * @throws IllegalArgumentException jeśli dokument skończył się przedwcześnie
     */
    private char currentChar() {
        if (idx >= json.length()) {
            throw new IllegalArgumentException("Nieoczekiwany koniec JSON");
        }
        return json.charAt(idx);
    }

    /**
     * Funkcja pomocnicza sprawdzająca, czy aktualny znak jest zgodny
     * z oczekiwanym, i przechodząca do następnego znaku.
     *
     * @param c oczekiwany znak
     * @throws IllegalArgumentException jeśli na wejściu jest inny znak
     */
    private void expect(char c) {
        if (idx >= json.length() || json.charAt(idx) != c) {
            throw new IllegalArgumentException("Oczekiwano '" + c + "' na pozycji " + idx);
        }
        idx++;
    }
}
