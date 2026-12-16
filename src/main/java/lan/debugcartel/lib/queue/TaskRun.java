package lan.debugcartel.lib.queue;

import java.util.concurrent.BlockingQueue;

import lan.debugcartel.lib.log.Log;

public class TaskRun<T> implements Runnable {

    private final static Log LOG = Log.Create(TaskRun.class.getName());

    private final TaskProcessor<T> _processor;
    private final BlockingQueue<T> _queue;
    private final String _queueName;
    public TaskRun(String queueName, TaskProcessor<T> processor, BlockingQueue<T> queue) {
        _queueName = queueName;
        _processor = processor;
        _queue = queue;
    }

    @Override
    public void run() {
        LOG.info("Task consumer starting");
        var count = 0L;
        var isContinue = true;
        while (isContinue) {
            try {
                var nextTask = _queue.take();
                if (nextTask == null) {
                    LOG.warning("Null task received");
                    continue;
                }
                LOG.info("Received " + _queueName + " task " + (count++));
                _processor.process(nextTask);
                LOG.info("Task processing completed");
            } catch (InterruptedException ie) {
                LOG.warning("Task process interrupted");
                isContinue = false;
            } catch (Throwable t) {
                LOG.failure(t, "Task process failed");
            }
        }
        LOG.info("Task consumer finishing");
    }
    
}
