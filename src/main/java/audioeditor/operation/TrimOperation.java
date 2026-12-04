package audioeditor.operation;

import audioeditor.exception.AppException;

public class TrimOperation extends AudioOperation {
    private double start;
    private double end;

    public TrimOperation(double start, double end) {
        this.start = start;
        this.end = end;
    }

    @Override
    public void validate(double duration) throws AppException {
        // 0.1 - запас, плеер считает длину MP3 неточно
        if (start < 0 || start >= end || end > duration + 0.1) {
            throw new AppException("Некорректный диапазон времени: начало должно быть меньше конца и длины трека");
        }
        if (end - start < 0.5) {
            throw new AppException("Фрагмент должен быть не короче 0.5 секунды");
        }
    }

    @Override
    public String getFilter(double duration) {
        return "atrim=start=" + start + ":end=" + end + ",asetpts=PTS-STARTPTS";
    }

    @Override
    public String getDescription() {
        return "с " + start + " по " + end + " сек";
    }

    @Override
    public double getNewDuration(double duration) {
        return Math.min(end, duration) - start;
    }
}
