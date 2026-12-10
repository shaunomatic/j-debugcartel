package lan.debugcartel.lib.net;

import java.io.IOException;
import java.nio.channels.SocketChannel;
import java.util.UUID;

public interface SocketRequestHandler {

    void handle(UUID connectionID, SocketChannel socketChannel) throws IOException;
    
    void handleConnectionLimitExceeded(SocketChannel socketChannel) throws IOException;

}
