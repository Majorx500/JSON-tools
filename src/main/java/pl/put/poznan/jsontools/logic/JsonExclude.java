package pl.put.poznan.jsontools.logic;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;


import java.util.*;

public class JsonExclude extends JsonToolsDecorator {
    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    public JsonExclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

    public String transform(String json) throws JsonProcessingException {
        JsonNode root = mapper.readTree(json);
        remove(root, keys);
        return mapper.writeValueAsString(root);
    }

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