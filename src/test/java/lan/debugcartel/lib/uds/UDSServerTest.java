package lan.debugcartel.lib.uds;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class UDSServerTest {

    private UDSRequestHandler requestHandler;

    @Before
    public void setUp() throws Exception {
        requestHandler = new UDSRequestHandler() {
            @Override public void handle(BufferedReader in, BufferedWriter out) throws IOException {
                String request;
                while ((request = in.readLine()) != null) {
                    out.write("Received: " + request);
                    out.newLine();
                    out.flush();
                }
            }
            @Override public void handleOverloaded(BufferedWriter out) throws IOException {
                out.write("We're full!");
                out.newLine();
                out.flush();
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

        try (var client = SocketChannel.open(address);
                BufferedReader in = new BufferedReader(
                        Channels.newReader(client, StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(
                        Channels.newWriter(client, StandardCharsets.UTF_8))) {

            out.write("hello form the client");
            out.newLine();
            out.flush();

            var response = in.readAllAsString();
            System.out.println("Got response: " + response);
        }
        //assertEquals("Response succeeded", response.statusCode(), 200);
        
    }
}


