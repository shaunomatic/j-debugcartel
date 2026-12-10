package lan.debugcartel.lib.net;

import java.nio.channels.SocketChannel;
import java.util.UUID;

import lan.debugcartel.lib.log.Log;

public class SocketHandler implements Runnable {

    private final static Log LOG = Log.Create(SocketHandler.class.getName());

    private final SocketConnectionHandler _connectionHandler;
    private final SocketChannel _socketChannel;
    private final UUID _connectionUUID;

    public SocketHandler(SocketConnectionHandler connectionHandler, SocketChannel socketChannel) {
        _connectionHandler = connectionHandler;
        _socketChannel = socketChannel;
        _connectionUUID = UUID.randomUUID();
    }

    @Override 
    public void run() {
        try (var socketChannel = _socketChannel) {
            LOG.info("Start Connection ID " + _connectionUUID);
            _connectionHandler.handle(_connectionUUID, socketChannel);
            LOG.info("Finish Connection ID " + _connectionUUID);
        } catch (Throwable t) {
            // The buck stops here. Do not let the exception hit the executor thread.
            LOG.failure(t, "Error handling request connection ID: " + 
                            _connectionUUID + ", error: " + t.getLocalizedMessage());
        }
    }

    public void handleConnectionLimitExceeded() {
        // This is the alternative to the run() which did not get a chance.
        // Attempt a cleanup at the protocol level.
        try (var socketChannel = _socketChannel) {
            _connectionHandler.handleConnectionLimitExceeded(socketChannel);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling overloaded request " +  t.getLocalizedMessage());
        }
    }

}
