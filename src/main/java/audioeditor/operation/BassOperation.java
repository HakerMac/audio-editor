package audioeditor.operation;

public class BassOperation extends RangeOperation {
    public BassOperation(double gain) {
        super("бас", gain, -15, 15);
    }

    @Override
    public String getFilter(double duration) {
        return "bass=f=100:g=" + value;
    }
}
