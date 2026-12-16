package lan.debugcartel.lib.net;

import java.nio.channels.SocketChannel;

import lan.debugcartel.lib.log.Log;

public class SocketHandler implements Runnable {

    private final static Log LOG = Log.Create(SocketHandler.class.getName());

    private final SocketConnectionHandler _connectionHandler;
    private final SocketConnectionLimitHandler _connectionLimitHandler;
    private final SocketChannel _socketChannel;
    private final long _connectionNumber;

    public SocketHandler(SocketConnectionHandler connectionHandler,
                         SocketConnectionLimitHandler connectionLimitHandler,
                         SocketChannel socketChannel,
                         long connectionNumber) {
        _connectionHandler = connectionHandler;
        _connectionLimitHandler = connectionLimitHandler;
        _socketChannel = socketChannel;
        _connectionNumber = connectionNumber;
    }

    @Override 
    public void run() {
        try (var socketChannel = _socketChannel) {
            LOG.info("Start Connection " + _connectionNumber);
            _connectionHandler.handle(_connectionNumber, socketChannel);
            LOG.info("Finish Connection ID " + _connectionNumber);
        } catch (Throwable t) {
            // The buck stops here. Do not let the exception hit the executor thread.
            LOG.failure(t, "Error handling request connection ID: " + 
                            _connectionNumber + ", error: " + t.getLocalizedMessage());
        }
    }

    public void handleConnectionLimitExceeded() {
        // This is the alternative to the run() which did not get a chance.
        // Attempt a cleanup at the protocol level.
        try (var socketChannel = _socketChannel) {
            _connectionLimitHandler.handleLimit(socketChannel);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling overloaded request " +  t.getLocalizedMessage());
        }
    }

}
