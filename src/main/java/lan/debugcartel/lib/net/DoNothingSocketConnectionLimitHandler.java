package lan.debugcartel.lib.net;

import java.io.IOException;
import java.nio.channels.SocketChannel;

import lan.debugcartel.lib.log.Log;

public class DoNothingSocketConnectionLimitHandler implements SocketConnectionLimitHandler {

    private final static Log LOG = Log.Create(DoNothingSocketConnectionLimitHandler.class.getName());

    @Override
    public void handleLimit(SocketChannel socketChannel) throws IOException {
        // Whatevs ...
        LOG.warning("Socket limit encountered for localAddress: " + socketChannel.getLocalAddress() + 
                    " remoteAddress: " + socketChannel.getRemoteAddress());
    }
}
