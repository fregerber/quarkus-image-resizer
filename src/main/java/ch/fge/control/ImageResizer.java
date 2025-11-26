package ch.fge.control;

import jakarta.enterprise.context.ApplicationScoped;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@ApplicationScoped
public class ImageResizer {

    public byte[] resize(byte[] input, ImageSize size) {
        return resize(read(new ByteArrayInputStream(input)), size);
    }

    public byte[] resize(Path path, ImageSize size) {
        return resize(read(path), size);
    }

    private byte[] resize(BufferedImage originalImage, ImageSize size) {
        double widthRatio = (double) size.getWidth() / originalImage.getWidth();
        double heightRatio = (double) size.getHeight() / originalImage.getHeight();
        double ratio = Math.min(widthRatio, heightRatio);
        int targetWidth = (int) (originalImage.getWidth() * ratio);
        int targetHeight = (int) (originalImage.getHeight() * ratio);
        var resizedImage = resize(originalImage, targetWidth, targetHeight);
        return writeToByteArray(resizedImage);
    }

    private BufferedImage resize(BufferedImage originalImage, int targetWidth, int targetHeight) {
        Image resultingImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_DEFAULT);
        BufferedImage outputImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        outputImage.getGraphics().drawImage(resultingImage, 0, 0, null);
        return outputImage;
    }

    private BufferedImage read(Path path) {
        try (var stream = Files.newInputStream(path)) {
            return read(stream);
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading image from " + path, e);
        }
    }

    private BufferedImage read(InputStream stream) {
        try {
            return Optional.ofNullable(ImageIO.read(stream))
                .orElseThrow(() -> new IllegalArgumentException("Input is not an image"));
        } catch (IOException e) {
            throw new IllegalArgumentException("Error reading stream", e);
        }
    }

    private byte[] writeToByteArray(BufferedImage image) {
        try (var output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new IllegalArgumentException("Error writing image to byte array", e);
        }
    }

}
