package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Porównuje dwa dokumenty JSON linia po linii i zwraca numery linii,
 * w których występują różnice.
 *
 * <p>Numery linii są liczone od 1. Linia jest uznawana za różniącą się,
 * gdy jej treść jest inna albo gdy istnieje tylko w jednym z dokumentów.</p>
 */
public class JsonCompareLine extends JsonCompareDecorator {

    /**
     * Tworzy dekorator porównujący dokumenty linia po linii.
     *
     * @param wrapper opakowywany obiekt porównujący
     */
    public JsonCompareLine(Comparator wrapper) {
        super(wrapper);
    }

    /**
     * Porównuje dwa dokumenty JSON linia po linii.
     *
     * @param json1 pierwszy dokument JSON
     * @param json2 drugi dokument JSON
     * @return numery linii z różnicami w postaci tekstowej, np. ["2", "5"]
     * @throws IllegalArgumentException jeśli którykolwiek dokument jest nullem
     * @throws JsonProcessingException jeśli któryś z dokumentów nie jest poprawnym JSON-em
     */


    @Override
    public List<String> compare(String json1, String json2) throws JsonProcessingException {
        List<String> base = super.compare(json1,json2);
        List<Integer> lineNumbers = compareLineNumbers(json1, json2);
        List<String> result = new ArrayList<>(lineNumbers.size());

        for (Integer lineNumber : lineNumbers) {
            result.add(String.valueOf(lineNumber));
        }

        return result;
    }

    /**
     * Porównuje dwa dokumenty JSON linia po linii i zwraca numery linii
     * z różnicami jako liczby całkowite.
     *
     * @param json1 pierwszy dokument JSON
     * @param json2 drugi dokument JSON
     * @return numery linii z różnicami, liczone od 1
     * @throws IllegalArgumentException jeśli którykolwiek dokument jest nullem
     */
    public List<Integer> compareLineNumbers(String json1, String json2) {
        if (json1 == null || json2 == null) {
            throw new IllegalArgumentException("Porównywane dokumenty JSON nie mogą być null");
        }

        String[] lines1 = json1.split("\\R", -1);
        String[] lines2 = json2.split("\\R", -1);

        int maxLines = Math.max(lines1.length, lines2.length);
        List<Integer> differentLines = new ArrayList<>();

        for (int i = 0; i < maxLines; i++) {
            String line1 = i < lines1.length ? lines1[i] : null;
            String line2 = i < lines2.length ? lines2[i] : null;

            if (!Objects.equals(line1, line2)) {
                differentLines.add(i + 1);
            }
        }

        return differentLines;
    }
}
