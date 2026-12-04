package audioeditor.service;

import audioeditor.dao.CoverDAO;
import audioeditor.exception.AppException;
import audioeditor.model.Track;

import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.sql.SQLException;
import java.util.Iterator;

// БП "Сохранение обложки"
public class CoverService {
    private static final long MAX_SIZE = 5 * 1024 * 1024;
    private static final long MAX_PIXELS = 40_000_000;
    private static final double MAX_SIDE = 1000;

    private CoverDAO coverDAO;
    private FileStorage storage;

    public CoverService(CoverDAO coverDAO, FileStorage storage) {
        this.coverDAO = coverDAO;
        this.storage = storage;
    }

    public void replace(Track track, String fileName, long size, InputStream input)
            throws AppException, IOException, SQLException {
        if (!fileName.toLowerCase().matches(".+\\.(jpg|jpeg|png)")) {
            throw new AppException("Неверный формат картинки. Нужен JPG или PNG");
        }
        if (size > MAX_SIZE) {
            throw new AppException("Превышен лимит размера обложки: не больше 5 МБ");
        }

        BufferedImage image = resize(readImage(input));
        String path = storage.newFileName(storage.getFolder(track.getFilePath()), "jpg");
        ImageIO.write(image, "jpg", storage.getFile(path));
        coverDAO.save(track.getId(), path, "image/jpeg");
    }

    private BufferedImage readImage(InputStream input) throws AppException {
        try (ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new AppException("Неверный формат картинки");
            }
            ImageReader reader = readers.next();
            String format = reader.getFormatName().toLowerCase();
            if (!format.equals("jpeg") && !format.equals("png")) {
                throw new AppException("Неверный формат картинки. Нужен JPG или PNG");
            }
            reader.setInput(stream);
            // слишком большая картинка займет всю память
            if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                throw new AppException("У картинки слишком большое разрешение");
            }
            return reader.read(0);
        } catch (IOException | IllegalArgumentException e) {
            throw new AppException("Картинка повреждена", e);
        }
    }

    // не больше 1000 точек по большей стороне
    private BufferedImage resize(BufferedImage image) {
        double scale = Math.min(1, MAX_SIDE / Math.max(image.getWidth(), image.getHeight()));
        int width = Math.max(1, (int) (image.getWidth() * scale));
        int height = Math.max(1, (int) (image.getHeight() * scale));

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = result.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, width, height, Color.WHITE, null);
        graphics.dispose();
        return result;
    }
}
