package audioeditor.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// одна строка истории обработок
public class AudioEdit {
    private int id;
    private String type;
    private String parameters;
    private String resultPath;
    private LocalDateTime createdAt;

    public AudioEdit(int id, String type, String parameters, String resultPath, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.parameters = parameters;
        this.resultPath = resultPath;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getParameters() { return parameters; }
    public String getResultPath() { return resultPath; }

    public String getTypeText() {
        if (type.equals("UPLOAD")) return "Оригинал";
        if (type.equals("TRIM")) return "Обрезка";
        if (type.equals("EFFECTS")) return "Эффекты";
        return "Возврат версии";
    }

    public String getCreatedText() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }
}
