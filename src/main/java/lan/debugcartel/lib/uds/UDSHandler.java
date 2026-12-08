package lan.debugcartel.lib.uds;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

import lan.debugcartel.lib.log.Log;

public class UDSHandler implements Runnable {

    private final static Log LOG = Log.Create(UDSHandler.class.getName());

    private final UDSRequestHandler _requestHandler;
    private final SocketChannel _socketChannel;

    public UDSHandler(UDSRequestHandler requestHandler, SocketChannel socketChannel) {
        _requestHandler = requestHandler;
        _socketChannel = socketChannel;
    }

    @Override 
    public void run() {
        try (SocketChannel client = _socketChannel;
                BufferedReader in = new BufferedReader(
                        Channels.newReader(client, StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(
                        Channels.newWriter(client, StandardCharsets.UTF_8))) {

            _requestHandler.handle(in, out);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling request %s", t.getLocalizedMessage());
        }
    }

    public void handleOverloaded() {
        try (SocketChannel client = _socketChannel;
                BufferedWriter out = new BufferedWriter(
                        Channels.newWriter(client, StandardCharsets.UTF_8))) {

            _requestHandler.handleOverloaded(out);
        } catch (Throwable t) {
            LOG.failure(t, "Error handling overloaded request %s", t.getLocalizedMessage());
        }
    }
}
