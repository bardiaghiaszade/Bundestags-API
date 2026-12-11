import data.ParliamentFactoryImpl;
import org.texttechnologylab.data.ParliamentService;
import rest.RESTHandler;

/**
 * Startet die Anwendung.
 */
public class Main {

    public static void main(String[] args) {
        ParliamentService service = new ParliamentService(new ParliamentFactoryImpl());
        new RESTHandler(service).start(7070);
        System.out.println("Server : http://localhost:7070");
    }
}