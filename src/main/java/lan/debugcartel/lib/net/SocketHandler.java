package lan.debugcartel.lib.uds;

import java.nio.channels.SocketChannel;

import lan.debugcartel.lib.log.Log;

public class SocketHandler implements Runnable {

    private final static Log LOG = Log.Create(SocketHandler.class.getName());

    private final SocketRequestHandler _requestHandler;
    private final SocketChannel _socketChannel;

    public SocketHandler(SocketRequestHandler requestHandler, SocketChannel socketChannel) {
        _requestHandler = requestHandler;
        _socketChannel = socketChannel;
    }

    @Override 
    public void run() {
        try (var client = _socketChannel) {
            _requestHandler.handle(client);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling request %s", t.getLocalizedMessage());
        }
    }

    public void handleConnectionLimitExceeded() {
        try (var client = _socketChannel) {
            _requestHandler.handleConnectionLimitExceeded(client);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling overloaded request %s", t.getLocalizedMessage());
        }
    }
}
