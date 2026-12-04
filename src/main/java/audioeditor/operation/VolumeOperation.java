package audioeditor.operation;

public class VolumeOperation extends RangeOperation {
    public VolumeOperation(double percent) {
        super("громкость", percent, 10, 300);
    }

    @Override
    public String getFilter(double duration) {
        return "volume=" + value / 100;
    }
}
