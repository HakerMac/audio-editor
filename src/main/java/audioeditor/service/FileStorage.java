package audioeditor.service;

import java.io.*;
import java.nio.file.Files;
import java.util.UUID;

// у каждого трека своя папка в data, в базе хранится путь от data
public class FileStorage {
    private File root;

    public FileStorage(String path) throws IOException {
        root = new File(path);
        Files.createDirectories(root.toPath());
    }

    public String createFolder() throws IOException {
        String name = UUID.randomUUID().toString(); // случайное имя
        Files.createDirectory(getFile(name).toPath());
        return name;
    }

    // из "папка/файл.mp3" получаем "папка"
    public String getFolder(String path) {
        return path.substring(0, path.indexOf('/'));
    }

    public String newFileName(String folder, String extension) {
        return folder + "/" + UUID.randomUUID() + "." + extension;
    }

    public File getFile(String path) {
        return new File(root, path);
    }

    public void save(InputStream input, String path) throws IOException {
        Files.copy(input, getFile(path).toPath());
    }

    public void deleteFolder(String name) throws IOException {
        File folder = getFile(name);
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                Files.delete(file.toPath());
            }
        }
        Files.deleteIfExists(folder.toPath());
    }
}
