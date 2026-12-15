package pl.put.poznan.jsontools.logic;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;

public class JsonInclude extends JsonToolsDecorator {
    private static final Logger logger = LoggerFactory.getLogger(JsonInclude.class);

    private final ObjectMapper mapper = new ObjectMapper();

    private Set<String> keys;

    public JsonInclude(Transformer tr, List<String> keys) {
        super(tr);
        this.keys = keys != null ? new HashSet<>(keys) : new HashSet<>();
    }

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