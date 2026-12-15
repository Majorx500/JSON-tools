package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public abstract class JsonCompareDecorator implements Comparator {
    protected final Comparator wrapper;

    protected JsonCompareDecorator(Comparator wrapper) {
        this.wrapper = wrapper;
    }

    @Override
    public List<String> compare(String json1, String json2) throws JsonProcessingException {
        return wrapper.compare(json1, json2);
    }
}