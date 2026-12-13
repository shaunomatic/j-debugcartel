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
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongUnaryOperator;

import lan.debugcartel.lib.log.Log;
import lan.debugcartel.lib.net.SocketHandler;
import lan.debugcartel.lib.net.DoNothingSocketConnectionLimitHandler;
import lan.debugcartel.lib.net.SocketConnectionHandler;
import lan.debugcartel.lib.net.SocketConnectionLimitHandler;

public class UDSServer {

    private final static Log LOG = Log.Create(UDSServer.class.getName());
    private final static LongUnaryOperator ADD_ONE = (x) -> x + 1;

    private final String _name;
    private final SocketConnectionHandler _connectionHandler;
    private final SocketConnectionLimitHandler _connectionLimitHandler;
    private final UDSPathResolver _udsPathResolver;

    private final AtomicBoolean _isContinue = new AtomicBoolean(true);
    private final AtomicLong _connectionCount = new AtomicLong(0);
    private final AtomicLong _connectionLimitCount = new AtomicLong(0);

    public UDSServer(String name, 
                     SocketConnectionHandler connectionHandler, 
                     SocketConnectionLimitHandler connectionLimitHandler,
                     UDSPathResolver udsPathResolver) {
        _name = name;
        _connectionHandler = connectionHandler;
        _connectionLimitHandler = connectionLimitHandler;
        _udsPathResolver = udsPathResolver;
    }

    public void signalStop() {
        _isContinue.set(false);
    }

    public Path getUDSFilePath() {
        var udsPath = _udsPathResolver.getUDSFilePath(_name);
        LOG.info("Using Unix Domain Socket file path: " + udsPath);
        return udsPath;
    }

    public void runServer(final ExecutorService executorService) throws IOException {
        LOG.info("Starting UnixDomainSocket server" + _name);
        final var path = getUDSFilePath();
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
                final var udsHandler =  new SocketHandler(_connectionHandler, 
                                                          _connectionLimitHandler, 
                                                          socketChannel, 
                                                          _connectionCount.updateAndGet(ADD_ONE));
                try {
                    executorService.execute(udsHandler);
                } catch (RejectedExecutionException ree) {
                    // Handle ThreadPoolExecutor.AbortPolicy
                    var limitCount = _connectionLimitCount.updateAndGet(ADD_ONE);
                    LOG.warning("ExecutorService limit count: " + limitCount);
                    udsHandler.handleConnectionLimitExceeded();
                } 
            }
            LOG.info("Stopping server " +  _name);
        } finally {
            Files.deleteIfExists(path); // Try to cleanup
        }
    }

    public long getConnectionCount() {
        return _connectionCount.get();
    }

    public long getConnectionLimitCount() {
        return _connectionLimitCount.get();
    }

    public record DaemonRuntime(Thread thread, UDSServer usdServer) {}

    public static DaemonRuntime createDaemon(final ExecutorService executorService, 
                                      final String serverName, 
                                      final SocketConnectionHandler handler,
                                      final SocketConnectionLimitHandler limitHandler,
                                      final UDSPathResolver udsPathResolver) {
        final var server = new UDSServer(serverName, handler, limitHandler, udsPathResolver);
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

    public static DaemonRuntime createDaemon(final ExecutorService executorService, 
                                      final String serverName, 
                                      final SocketConnectionHandler handler) {
        return createDaemon(executorService, serverName, handler, 
            new DoNothingSocketConnectionLimitHandler(), new HomeUDSPathResolver());
   }
}
