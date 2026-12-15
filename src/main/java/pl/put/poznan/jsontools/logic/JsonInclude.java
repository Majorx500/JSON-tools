package pl.put.poznan.jsontools.logic;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;


import java.util.*;

public class JsonInclude extends JsonToolsDecorator {
    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    public JsonInclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

    public String transform(String json) throws JsonProcessingException {
        String base = super.transform(json);
        JsonNode root = mapper.readTree(base);
        remove(root, keys);
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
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