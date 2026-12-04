package audioeditor.model;

import java.util.HashMap;

// сведения о файле от программы ffprobe
public class AudioInfo {
    private HashMap<String, String> values;

    public AudioInfo(HashMap<String, String> values) {
        this.values = values;
    }

    public String getFormat() { return values.get("format_name"); }
    public double getDuration() { return Double.parseDouble(values.get("duration")); }
    public String getTag(String name) { return values.getOrDefault("tag:" + name, ""); }
}
