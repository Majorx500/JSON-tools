package pl.put.poznan.jsontools.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CompareRequest {
    private static final ObjectMapper mapper = new ObjectMapper();

    private String json1;
    private String json2;

    public void setJson1(Object json1){
        this.json1 = toJsonString(json1);
    }

    public void setJson2(Object json2){
        this.json2 = toJsonString(json2);
    }

    public String getJson1(){
        return json1;
    }

    public String getJson2(){
        return json2;
    }

    private static String toJsonString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof JsonNode) {
            JsonNode node = (JsonNode) value;
            return node.isTextual() ? node.asText() : node.toString();
        }
        if (value instanceof String) {
            return (String) value;
        }
        try {
            return mapper.writeValueAsString(value);
        }
        catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Niepoprawny format JSON", e);
        }
    }
}
