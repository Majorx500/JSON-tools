package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

public interface Transformer {

    String transform(String json) throws JsonProcessingException;
}
