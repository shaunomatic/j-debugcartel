package lan.debugcartel.lib.uds;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import lan.debugcartel.lib.net.SocketRequestHandler;

import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class UDSServerTest {

    private SocketRequestHandler requestHandler;

    @Before
    public void setUp() throws Exception {
        requestHandler = new SocketRequestHandler() {
            @Override public void handle(SocketChannel sc) throws IOException {
                var buffer = ByteBuffer.allocate(64 * 1024);
                int bytesRead = sc.read(buffer);
                if (bytesRead > 0) {
                    buffer.flip();
                    var request = StandardCharsets.UTF_8.decode(buffer);
                    System.out.println("SERVER - received request:" + request);
                    var response = "Received: " + request;
                    sc.write(ByteBuffer.wrap(response.getBytes(StandardCharsets.UTF_8)));
                }
            }
            @Override public void handleConnectionLimitExceeded(SocketChannel sc) throws IOException {
                var response = "We're full!";
                sc.write(ByteBuffer.wrap(response.getBytes(StandardCharsets.UTF_8)));
            }
        };
    }

	@Test
	public void testServer() throws Exception {
        var serverName = "test";
        var server = new UDSServer(serverName, requestHandler);
        var executorService = Executors.newSingleThreadExecutor();
        System.out.println("Starting server");
        var thread = Thread.ofPlatform()
            .daemon()
            .start(() ->  {
                try {
                    server.runServer(executorService);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        
        System.out.println("Wait to start client");
        Thread.sleep(3000);
        System.out.println("Starting client ...");

        assertTrue("server is still alive", thread.isAlive());

        var path = UDSServer.getUDSFilePath(serverName);
        var address = UnixDomainSocketAddress.of(path);

        var result = "";
        try (var client = SocketChannel.open(address)) {

            var request = "Hello from the client";
            client.write(ByteBuffer.wrap(request.getBytes(StandardCharsets.UTF_8)));

            var buffer = ByteBuffer.allocate(64 * 1024);
            int bytesRead = client.read(buffer);
            if (bytesRead > 0) {
                buffer.flip();
                var response = StandardCharsets.UTF_8.decode(buffer);
                System.out.println("Got response: " + response);
                result = response.toString();
            } else {
                System.out.println("Ya gave be nothin' !");
            }
        }
        assertTrue("Check that we got a result", !result.isEmpty());
        
    }
}


