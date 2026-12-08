package lan.debugcartel.lib.uds;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

import lan.debugcartel.lib.log.Log;

public class UDSServer {

    private final static Log LOG = Log.Create(UDSServer.class.getName());

    private final String _name;
    private final UDSRequestHandler _handler;
    private final AtomicBoolean _isContinue = new AtomicBoolean(true);

    public static Path getUDSFilePath(String serverName) {
        return Path.of(System.getProperty("user.home")).resolve(serverName + ".socket");
    }

    public UDSServer(String name, UDSRequestHandler handler) {
        _name = name;
        _handler = handler;
    }

    public void signalStop() {
        _isContinue.set(false);
    }

    public void runServer(ExecutorService executorService) throws IOException {
        LOG.info("Starting UnixDomainSocket server %s", _name);
        var path = getUDSFilePath(_name);
        LOG.info("Using socket file %s", path);
        Files.deleteIfExists(path); // Remove a leftover socket file

        var address = UnixDomainSocketAddress.of(path);

        try (var server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(address);
            LOG.info("Waiting for clients ...");
            while (_isContinue.get()) {
                UDSHandler udsHandler = null;
                try {
                    udsHandler = new UDSHandler(_handler, server.accept());
                    executorService.execute(udsHandler);
                } catch (RejectedExecutionException ree) {
                    // Handle ThreadPoolExecutor.AbortPolicy
                    LOG.warning("ExecutorService full");
                    udsHandler.handleOverloaded();
                }
                udsHandler = null;
            }
            LOG.info("Server %s stopping", _name);
        } finally {
            Files.deleteIfExists(path); // Try to cleanup
        }
    }
}
