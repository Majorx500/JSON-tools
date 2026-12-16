package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;

/**
 * Klasa odpowiedzialna za minifikację pliku JSON.
*/

public class JsonMinifier extends JsonToolsDecorator {
    private static final Logger logger = LoggerFactory.getLogger(JsonMinifier.class);

    private final JsonFactory factory = new JsonFactory();

    /**
     * Tworzy dekorator minifikujący wynik podanej transformacji.
     *
     * @param tr opakowywana transformacja
     */
    public JsonMinifier(Transformer tr){
        super(tr);
    }

    /**
     * Minifikuje plik JSON, usuwając białe znaki spoza napisów,
     * i zwraca wynik. Kolejność kluczy i zapis liczb pozostają bez zmian.
     *
     * @param json dokument JSON do zminifikowania
     * @return zminifikowany dokument JSON
     * @throws IllegalArgumentException jeśli dokument jest pusty lub niepoprawny
     * @throws JsonProcessingException jeśli opakowana transformacja odrzuci dokument jako niepoprawny JSON
    */
    public String transform(String json) throws JsonProcessingException {
        String base = super.transform(json);
        if (base == null) {
            throw new IllegalArgumentException("Wejściowy JSON nie może być nullem.");
        }

        StringWriter out = new StringWriter(base.length());

        try (JsonParser parser = factory.createParser(base);
             JsonGenerator generator = factory.createGenerator(out)) {

            if (parser.nextToken() == null) {
                throw new IllegalArgumentException("Wejściowy JSON nie może być pusty.");
            }

            copyValue(parser, generator);

            // Sprawdź, czy po dokumencie nie ma dodatkowych danych
            if (parser.nextToken() != null) {
                throw new IllegalArgumentException(
                        "Nieoczekiwane dane po zakończeniu dokumentu JSON" + describe(parser.getTokenLocation()) + ".");
            }
        } catch (JsonProcessingException e) {
            logger.debug("Minifikacja nie powiodla sie{}", describe(e.getLocation()));
            throw new IllegalArgumentException(
                    "Niepoprawny JSON" + describe(e.getLocation()) + ": " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return out.toString();
    }

    /**
     * Funkcja pomocnicza do przepisania jednej wartości JSON.
     * Przepisuje kolejne tokeny bez białych znaków między nimi.
     *
     * @param parser parser ustawiony na pierwszym tokenie wartości
     * @param generator generator zapisujący zminifikowany wynik
     * @throws IOException jeśli dokument jest niepoprawny
    */
    private void copyValue(JsonParser parser, JsonGenerator generator) throws IOException {
        int depth = 0;

        do {
            JsonToken token = parser.currentToken();

            // Liczby przepisz jako tekst, aby nie zmienić ich zapisu
            if (token.isNumeric()) {
                generator.writeNumber(parser.getText());
            } else {
                generator.copyCurrentEvent(parser);
            }

            // Śledzenie głębokości zagnieżdżenia
            if (token.isStructStart()) {
                depth++;
            } else if (token.isStructEnd()) {
                depth--;
            }
        } while (depth > 0 && parser.nextToken() != null);
    }

    /**
     * Funkcja pomocnicza do opisania pozycji błędu w dokumencie.
     *
     * @param location pozycja zgłoszona przez parser
     * @return opis pozycji albo pusty napis, jeśli pozycja jest nieznana
    */
    private String describe(JsonLocation location) {
        if (location == null) {
            return "";
        }

        return " (linia " + location.getLineNr() + ", kolumna " + location.getColumnNr() + ")";
    }
}
