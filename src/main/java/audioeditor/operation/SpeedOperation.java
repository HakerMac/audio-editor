package audioeditor.operation;

public class SpeedOperation extends RangeOperation {
    public SpeedOperation(double speed) {
        super("скорость", speed, 0.5, 2);
    }

    @Override
    public String getFilter(double duration) {
        return "atempo=" + value;
    }

    @Override
    public double getNewDuration(double duration) {
        return duration / value;
    }
}
