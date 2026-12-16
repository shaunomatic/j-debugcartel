package lan.debugcartel.lib.queue;

public class SingleTaskProcessorCreatorImpl<T>  implements TaskProcessorCreator<T> {

    private final TaskProcessor<T> _processor;

    public SingleTaskProcessorCreatorImpl(TaskProcessor<T> processor) {
        _processor = processor;
    }

    @Override
    public TaskProcessor<T> create() {
        return _processor;
    }
}
