package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;

/**
 * Klasa odpowiedzialna za porównanie dwóch plików JSON.
*/

public class JsonCompare implements Comparator{
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Porównuje dwa pliki JSON, wykorzystując algorytm rekurencyjny
     * DFS, i zwraca listę wykrytych różnic.
     *
     * @param json1 pierwszy dokument JSON
     * @param json2 drugi dokument JSON
     * @return lista wykrytych różnic
     * @throws JsonProcessingException jeśli któryś z dokumentów nie jest poprawnym JSON-em
    */
    @Override
    public List<String> compare(String json1, String json2) throws JsonProcessingException {
        JsonNode root1 = mapper.readTree(json1);
        JsonNode root2 = mapper.readTree(json2);

        List<String> differences = new ArrayList<>();
        compareNodes(root1, root2, "", differences);
        return differences;
    }

    /**
     * Funkcja pomocnicza do porównania 2 węzłów JSON.
     * Sprawdza klucze obiektów, elementy tablic i wartości.
     *
     * @param node1 węzeł z pierwszego dokumentu JSON
     * @param node2 węzeł z drugiego dokumentu JSON
     * @param path ścieżka wskazująca aktualne położenie
     * @param differences lista, do której dodawane są różnice
    */
    private void compareNodes(JsonNode node1, JsonNode node2, String path, List<String> differences) {
        // Porównanie obieków JSON
        if (node1.isObject() && node2.isObject()) {
            ObjectNode obj1 = (ObjectNode) node1;
            ObjectNode obj2 = (ObjectNode) node2;

            // Sprawdź klucze pierwszego obiektu
            Iterator<String> iterator1 = obj1.fieldNames();

            while (iterator1.hasNext()) {
                String fieldName = iterator1.next();

                String currentPath;
                if (path.isEmpty()) {
                    currentPath = fieldName;
                } else {
                    currentPath = path + "." + fieldName;
                }

                if (!obj2.has(fieldName)) {
                    differences.add("Brak klucza w drugim JSON: '" + currentPath + "'");
                } else {
                    compareNodes(obj1.get(fieldName), obj2.get(fieldName), currentPath, differences);
                }
            }

            // Sprawdź dodatkowe klucze drugiego obiektu
            Iterator<String> iterator2 = obj2.fieldNames();

            while (iterator2.hasNext()) {
                String fieldName = iterator2.next();

                if (!obj1.has(fieldName)) {
                    String currentPath;
                    if (path.isEmpty()) {
                        currentPath = fieldName;
                    } else {
                        currentPath = path + "." + fieldName;
                    }

                    differences.add("Dodatkowy klucz w drugim JSON: '" + currentPath +"'");
                }
            }
        }
        // Porównanie tablic JSON
        else if (node1.isArray() && node2.isArray()) {

            int max = Math.max(node1.size(), node2.size());

            for (int i = 0; i < max; i++) {
                String currentPath = path + "[" + i + "]";

                if (i >= node2.size()) {
                    differences.add("Brak elementu w drugim JSON: '" + currentPath +"'");
                } else if (i >= node1.size()) {
                    differences.add("Dodatkowy element w drugim JSON: '" + currentPath +"'");
                } else {
                    compareNodes(node1.get(i), node2.get(i), currentPath, differences);
                }
            }
        }
        // Porównanie wartości liści
        else if (!node1.equals(node2)) {
            if(path.isEmpty())
                path = "[]";

            differences.add("Różne wartości w '" + path + "': '" + node1.asText() + "' : '" + node2.asText() + "'");
        }
    }
}