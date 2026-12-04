package audioeditor.operation;

import audioeditor.exception.AppException;

// операция с одним числом, у которого есть границы
public abstract class RangeOperation extends AudioOperation {
    protected double value;
    private String name;
    private double min;
    private double max;

    public RangeOperation(String name, double value, double min, double max) {
        this.name = name;
        this.value = value;
        this.min = min;
        this.max = max;
    }

    @Override
    public void validate(double duration) throws AppException {
        if (value < min || value > max) {
            throw new AppException("Недопустимое значение (" + name + "): можно от " + min + " до " + max);
        }
    }

    @Override
    public String getDescription() {
        return name + " " + value;
    }
}
