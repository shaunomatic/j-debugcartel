package lan.debugcartel.lib.queue;

public interface TaskProcessor<T> {

    void process(T task) throws InterruptedException;

}
