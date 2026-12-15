package pl.put.poznan.jsontools.logic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public abstract class JsonToolsDecorator implements Transformer {

    protected Transformer wrapper;

    protected final ObjectMapper mapper = new ObjectMapper();

    public JsonToolsDecorator(Transformer tr){
        this.wrapper = tr;
    }

    @Override
    public String transform(String json) throws JsonProcessingException{
        return wrapper.transform(json);
    }
}
