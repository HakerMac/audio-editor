package audioeditor.exception;

// ошибка, текст которой можно показать пользователю
public class AppException extends Exception {
    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
