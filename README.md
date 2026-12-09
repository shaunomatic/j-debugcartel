# j-debugcartel

## Build

```sh
mvn verify
```

## Test

```sh
mvn test
# Or for single test class
mvn -Dtest=ConsoleLogTest test
```

## ExecutorService

### Backpressure

How a bounded thread pool helps
A ThreadPoolExecutor can limit both the number of worker threads and the number of tasks waiting in its queue. For example, with 8 workers and a queue that holds 100 tasks, it can have up to 108 tasks running or waiting before its rejection policy applies.

Configuration	Effect
Worker limit	Caps concurrent task execution
Bounded queue	Caps tasks waiting for workers
Full pool and queue	Triggers the configured rejection policy
An unbounded queue can keep accepting tasks, but may grow until memory is exhausted if work arrives faster than it is processed.

CallerRunsPolicy applies backpressure
When the pool and queue are full, CallerRunsPolicy runs the rejected task in the thread that called execute(). That thread is temporarily busy doing the work instead of submitting more tasks, which slows the producer and gives workers time to catch up.

```java
var executor = new ThreadPoolExecutor(
    8, 8,   // core and max threds
    0L, TimeUnit.MILLISECONDS,  // keep-alive (irrelevant here?)
    new ArrayBlockingQueue<>(100),  // bounded queue
    new ThreadPoolExecutor.CallerRunsPolicy()  // rejection policy
);
```

Other policies:
https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/RejectedExecutionHandler.html

May prefer ThreadPoolExecutor.AbortPolicy which will throw RejectedExecutionException


Server
```java
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public class Server {
    public static void main(String[] args) throws Exception {
        Path path = Path.of("/tmp/java-example.sock");
        Files.deleteIfExists(path); // Remove a leftover socket file

        try (var server =
                     ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
            server.bind(UnixDomainSocketAddress.of(path));
            System.out.println("Waiting for client...");

            try (var client = server.accept()) {
                var buffer = ByteBuffer.allocate(1024);
                client.read(buffer);
                buffer.flip();
                System.out.println(StandardCharsets.UTF_8.decode(buffer));
            }
        } finally {
            Files.deleteIfExists(path); // Socket files are not removed automatically
        }
    }
}

```

Client
```java
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Client {
    public static void main(String[] args) throws Exception {
        var address =
                UnixDomainSocketAddress.of(Path.of("/tmp/java-example.sock"));

        try (var client = SocketChannel.open(address)) {
            client.write(ByteBuffer.wrap(
                    "Hello from the client".getBytes(StandardCharsets.UTF_8)));
        }
    }
}

```

EOT (Ctrl-D) : \u0004
EOF (Ctrl-Z) : \u001a

Content-Type: text/html; charset=utf-8



https://docs.oracle.com/en/java/javase/25/core/internet-protocol-and-unix-domain-sockets-nio-example.html