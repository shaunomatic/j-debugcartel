package lan.debugcartel.lib.net;

import java.io.IOException;
import java.nio.channels.SocketChannel;

public interface SocketConnectionLimitHandler {

    void handleLimit(SocketChannel socketChannel) throws IOException;

}
