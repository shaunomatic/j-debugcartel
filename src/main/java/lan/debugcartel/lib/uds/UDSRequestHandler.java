package lan.debugcartel.lib.uds;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

public interface UDSRequestHandler {

    void handle(BufferedReader in, BufferedWriter out) throws IOException;
    
    void handleOverloaded(BufferedWriter out) throws IOException;

}
