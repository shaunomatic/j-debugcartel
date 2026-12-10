package lan.debugcartel.lib.uds;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

import lan.debugcartel.lib.log.Log;
import lan.debugcartel.lib.net.SocketHandler;
import lan.debugcartel.lib.net.SocketConnectionHandler;

public class UDSServer {

    private final static Log LOG = Log.Create(UDSServer.class.getName());

    private final String _name;
    private final SocketConnectionHandler _connectionHandler;
    private final AtomicBoolean _isContinue = new AtomicBoolean(true);

    public static Path getUDSFilePath(final String serverName) {
        return Path.of(System.getProperty("user.home")).resolve(serverName + ".socket");
    }

    public UDSServer(String name, SocketConnectionHandler connectionHandler) {
        _name = name;
        _connectionHandler = connectionHandler;
    }

    public void signalStop() {
        _isContinue.set(false);
    }

    public void runServer(final ExecutorService executorService) throws IOException {
        LOG.info("Starting UnixDomainSocket server" + _name);
        final var path = getUDSFilePath(_name);
        LOG.info("Using socket file " +  path);
        Files.deleteIfExists(path); // Remove a leftover socket file

        final var address = UnixDomainSocketAddress.of(path);

        try (var server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            // Blocking should be the default but setting explicitly
            server.configureBlocking(true);
            server.bind(address);
            
            LOG.info("Waiting for clients ...");
            while (_isContinue.get()) {
                final var socketChannel = server.accept();
                if (socketChannel == null) continue;
                final var udsHandler =  new SocketHandler(_connectionHandler, socketChannel);
                try {
                    executorService.execute(udsHandler);
                } catch (RejectedExecutionException ree) {
                    // Handle ThreadPoolExecutor.AbortPolicy
                    LOG.warning("ExecutorService full");
                    udsHandler.handleConnectionLimitExceeded();
                } 
            }
            LOG.info("Stopping server " +  _name);
        } finally {
            Files.deleteIfExists(path); // Try to cleanup
        }
    }

    public record DaemonRuntime(Thread thread, UDSServer usdServer) {}

    public static DaemonRuntime createDaemon(final ExecutorService executorService, 
                                      final String serverName, 
                                      final SocketConnectionHandler handler) {
        final var server = new UDSServer(serverName, handler);
        final var thread = Thread.ofPlatform()
            .daemon()
            .start(() ->  {
                try {
                    server.runServer(executorService);
                } catch (Throwable t) {
                    LOG.failure(t, "Daemon thread failure for server: " + serverName);
                }
            });
        return new DaemonRuntime(thread, server);
    }
}
