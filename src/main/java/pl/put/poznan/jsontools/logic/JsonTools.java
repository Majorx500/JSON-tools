package pl.put.poznan.jsontools.logic;
import java.util.Arrays;

/**
 * Przykładowa klasa z szablonu projektu, pokazująca, że logika powinna znajdować się poza usługą REST.
 */
public class JsonTools {

    private final String[] json;

    /**
     * Tworzy obiekt przechowujący podaną tablicę napisów.
     * test test
     * @param json tablica napisów do przechowania 
     */
    public JsonTools(String[] json){
        this.json = json;
    }

    /**
     * Zwraca tablicę przekazaną w konstruktorze.
     *
     * @return tablica napisów bez zmian
     */
    public String[] transform(){
			return json;
		}
}
