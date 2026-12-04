package audioeditor.service;

public class TextUtil {
    // заменяем переносы и служебные символы пробелами
    public static String clean(String text) {
        return text.replaceAll("\\p{Cntrl}", " ").trim();
    }

    // строка должна поместиться в столбец базы
    public static String limit(String text, int length) {
        if (text.length() > length) {
            return text.substring(0, length);
        }
        return text;
    }
}
