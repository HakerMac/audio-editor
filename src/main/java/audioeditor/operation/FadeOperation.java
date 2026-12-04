package audioeditor.operation;

import audioeditor.exception.AppException;

// плавное начало и конец
public class FadeOperation extends AudioOperation {
    private double fadeIn;
    private double fadeOut;

    public FadeOperation(double fadeIn, double fadeOut) {
        this.fadeIn = fadeIn;
        this.fadeOut = fadeOut;
    }

    @Override
    public void validate(double duration) throws AppException {
        if (fadeIn < 0 || fadeOut < 0 || fadeIn + fadeOut > duration) {
            throw new AppException("Плавное начало и конец не помещаются в длину трека");
        }
    }

    @Override
    public String getFilter(double duration) {
        String start = "afade=t=in:st=0:d=" + fadeIn;
        String end = "afade=t=out:st=" + (duration - fadeOut) + ":d=" + fadeOut;
        if (fadeOut == 0) return start;
        if (fadeIn == 0) return end;
        return start + "," + end;
    }

    @Override
    public String getDescription() {
        return "плавное начало " + fadeIn + " сек, конец " + fadeOut + " сек";
    }
}
