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

##  NIO Sockets

https://docs.oracle.com/en/java/javase/25/core/internet-protocol-and-unix-domain-sockets-nio-example.html

## Control Chars

EOT (Ctrl-D) : \u0004
EOF (Ctrl-Z) : \u001a

Content-Type: text/html; charset=utf-8

