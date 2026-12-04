package audioeditor.operation;

import audioeditor.exception.AppException;

// общий родитель всех операций со звуком
public abstract class AudioOperation {
    // проверить параметры
    public abstract void validate(double duration) throws AppException;

    // строка фильтра для FFmpeg
    public abstract String getFilter(double duration);

    // текст для истории
    public abstract String getDescription();

    // обычно длина трека не меняется
    public double getNewDuration(double duration) {
        return duration;
    }
}
