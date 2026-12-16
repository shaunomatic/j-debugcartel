package lan.debugcartel.lib.net;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public interface SocketConnectionHandler {

    void handle(long connectionNumber, SocketChannel socketChannel) throws IOException;
    
}
