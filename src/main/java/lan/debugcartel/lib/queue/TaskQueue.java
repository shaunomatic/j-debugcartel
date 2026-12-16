package lan.debugcartel.lib.queue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import lan.debugcartel.lib.log.Log;

public class TaskQueue<T> {
   
    private final static Log LOG = Log.Create(TaskQueue.class.getName());

    private final BlockingQueue<T> _queue;
    private final String _name;
    private final TaskProcessorCreator<T> _processorCreator;
    private final Thread[] _threads;
    private final Object _threadsMonitor = new Object();

    public TaskQueue(String name, 
                    int queueLength, 
                    TaskProcessorCreator<T> processorCreator, 
                    int threadPoolSize) {
        _name = name;
        _queue = new ArrayBlockingQueue<T>(queueLength, true);
        _processorCreator = processorCreator;
        _threads = new Thread[threadPoolSize];
        for (int i = 0; i < _threads.length; i++) _threads[i] = null;
    }

    public TaskQueue(String name, 
                    int queueLength,
                    TaskProcessor<T> processor) {
        this(name, queueLength, new SingleTaskProcessorCreatorImpl<>(processor), 1);
    } 

    public void start() {
        LOG.info("Starting task queue " + _name);
        synchronized(_threadsMonitor) {
            for (int i = 0; i < _threads.length; i++) {
                if (_threads[i] != null) {
                    LOG.warning("Found an existing thread instance at pool index: " + i);
                    continue;
                }
                _threads[i] = new Thread(new TaskRun<T>(_name, _processorCreator.create(), _queue), _name + i);
                _threads[i].start();
            }
        }
    }

    public void stop() {
        LOG.info("Stopping task queue " + _name);
        synchronized(_threadsMonitor) {
            for (int i = 0; i < _threads.length; i++) {
                var thread = _threads[i];
                if (thread == null) continue;
                _threads[i] = null;
                thread.interrupt();
            }
        }
    }

    public int getQueueSize() {
        return _queue.size();
    } 

    public boolean submit(T t, long timeout, TimeUnit unit) throws InterruptedException {
        return  _queue.offer(t, timeout, unit);
    }
}
