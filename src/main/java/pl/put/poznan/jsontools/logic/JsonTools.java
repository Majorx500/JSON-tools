package pl.put.poznan.jsontools.logic;

/**
 * This is just an example to show that the logic should be outside the REST service.
 */
public class JsonTools {

    private final String[] json;

    public JsonTools(String[] json){
        this.json = json;
    }

    public String transform(String text){
        // of course, normally it would do something based on the transforms
        return text.toUpperCase();
    }
}
