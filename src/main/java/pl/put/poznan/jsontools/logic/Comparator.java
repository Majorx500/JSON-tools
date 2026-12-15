package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface Comparator {
    List<String> compare(String json1, String json2) throws JsonProcessingException;
}
