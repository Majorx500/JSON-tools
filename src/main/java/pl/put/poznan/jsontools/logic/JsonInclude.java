package pl.put.poznan.jsontools.logic;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;

/**
 * Dekorator usuwający z dokumentu JSON wskazane klucze.
 * Klucz z listy jest usuwany razem z całą swoją zawartością, na każdym
 * poziomie zagnieżdżenia. W REST API odpowiada transformacji {@code exclude}.
 */
public class JsonInclude extends JsonToolsDecorator {
    private static final Logger logger = LoggerFactory.getLogger(JsonInclude.class);

    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    /**
     * Tworzy dekorator usuwający wskazane klucze.
     *
     * @param tr opakowywana transformacja
     * @param keys nazwy kluczy, które mają zostać usunięte z dokumentu;
     *             {@code null} jest traktowany jak pusta lista
     */
    public JsonInclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

    /**
     * Wykonuje opakowaną transformację, a następnie usuwa z jej wyniku
     * wskazane klucze. Wynik jest formatowany z wcięciami, gdy dokument
     * po opakowanej transformacji był wieloliniowy; w przeciwnym razie zajmuje jedną linię.
     *
     * @param json dokument JSON do przefiltrowania
     * @return dokument JSON bez wskazanych kluczy
     * @throws JsonProcessingException jeśli dokument nie jest poprawnym JSON-em
     */
    public String transform(String json) throws JsonProcessingException {
        String base = super.transform(json);
        logger.debug("Liczba kluczy do usuniecia: {}", keys.size());
        boolean multiline = base.indexOf('\n') >= 0 || base.indexOf('\r') >= 0;
        JsonNode root = mapper.readTree(base);
        remove(root, keys);
        if(multiline)
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        else
            return mapper.writeValueAsString(root);
    }

    /**
     * Funkcja pomocnicza usuwająca z węzła wskazane klucze.
     * Rekurencyjnie przechodzi po obiektach i tablicach.
     *
     * @param node przetwarzany węzeł JSON
     * @param keys nazwy kluczy do usunięcia
     */
    private void remove(JsonNode node, Set<String> keys) {
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            obj.remove(keys);                          
            obj.elements().forEachRemaining(child -> remove(child, keys));
        } else if (node.isArray()) {
            node.forEach(child -> remove(child, keys)); 
        }
    }
}