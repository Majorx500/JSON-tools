package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Dekorator pozostawiający w dokumencie JSON wyłącznie wskazane klucze.
 * Klucz spoza listy jest usuwany razem z całą swoją zawartością, na każdym
 * poziomie zagnieżdżenia. W REST API odpowiada transformacji {@code include}.
 */
public class JsonExclude extends JsonToolsDecorator {
    private static final Logger logger = LoggerFactory.getLogger(JsonExclude.class);

    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    /**
     * Tworzy dekorator pozostawiający wskazane klucze.
     *
     * @param tr opakowywana transformacja
     * @param keys nazwy kluczy, które mają pozostać w dokumencie;
     *             {@code null} jest traktowany jak pusta lista
     */
    public JsonExclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

    /**
     * Wykonuje opakowaną transformację, a następnie usuwa z jej wyniku
     * wszystkie klucze spoza listy. Wynik jest formatowany z wcięciami, gdy dokument
     * po opakowanej transformacji był wieloliniowy; w przeciwnym razie zajmuje jedną linię.
     *
     * @param json dokument JSON do przefiltrowania
     * @return dokument JSON zawierający tylko wskazane klucze
     * @throws JsonProcessingException jeśli dokument nie jest poprawnym JSON-em
     */
    public String transform(String json) throws JsonProcessingException {
        String base = super.transform(json);
        logger.debug("Liczba kluczy do zachowania: {}", keys.size());
        boolean multiline = base.indexOf('\n') >= 0 || base.indexOf('\r') >= 0;
        JsonNode root = mapper.readTree(base);
        retain(root, keys);
        if(multiline)
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        else
            return mapper.writeValueAsString(root);
    }

    /**
     * Funkcja pomocnicza usuwająca z węzła klucze spoza listy.
     * Rekurencyjnie przechodzi po obiektach i tablicach.
     *
     * @param node przetwarzany węzeł JSON
     * @param keys nazwy kluczy, które mają pozostać
     */
    private void retain(JsonNode node, Set<String> keys) {
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            List<String> toRemove = new ArrayList<>();
            obj.fieldNames().forEachRemaining(name -> {
                if (!keys.contains(name)) {
                    toRemove.add(name);
                }
            });
            obj.remove(toRemove);
            obj.elements().forEachRemaining(child -> retain(child, keys));
        } else if (node.isArray()) {
            node.forEach(child -> retain(child, keys));
        }
    }

}
