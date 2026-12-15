package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class JsonInclude extends JsonToolsDecorator {
    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    public JsonInclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

    public String format(String json, Set<String> keys) throws Exception {
        JsonNode root = mapper.readTree(json);
        retain(root, keys);
        return mapper.writeValueAsString(root);
    }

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
