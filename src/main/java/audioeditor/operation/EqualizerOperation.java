package audioeditor.operation;

// одна полоса эквалайзера
public class EqualizerOperation extends RangeOperation {
    private int frequency;

    public EqualizerOperation(int frequency, double gain) {
        super(frequency + " Гц", gain, -15, 15);
        this.frequency = frequency;
    }

    @Override
    public String getFilter(double duration) {
        return "equalizer=f=" + frequency + ":t=q:w=1:g=" + value;
    }
}
