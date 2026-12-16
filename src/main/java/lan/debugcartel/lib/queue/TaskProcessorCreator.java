package lan.debugcartel.lib.queue;

public interface TaskProcessorCreator<T> {

    TaskProcessor<T> create();

}
