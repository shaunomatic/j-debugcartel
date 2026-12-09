package lan.debugcartel.lib.uds;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public interface SocketRequestHandler {

    void handle(SocketChannel socketChannel) throws IOException;
    
    void handleConnectionLimitExceeded(SocketChannel socketChannel) throws IOException;

}
