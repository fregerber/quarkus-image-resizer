package ch.fge.control;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import static ch.fge.control.ImageSize.SMALL;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageResizerTest {

    private static Path pathToImage;
    private final ImageResizer resizer = new ImageResizer();

    @BeforeAll
    static void beforeAll() throws Exception {
        pathToImage = Path.of(Objects.requireNonNull(ImageResizerTest.class.getResource("/sample.jpg")).toURI());
    }

    @ParameterizedTest
    @EnumSource(ImageSize.class)
    void resizeImage_sampleImage_imageResized(ImageSize size) throws Exception {
        // act
        var data = resizer.resize(pathToImage, size);

        // assert
        var image = readImage(data);
        assertTrue(image.getWidth() <= size.getWidth());
        assertTrue(image.getHeight() <= size.getHeight());
    }

    @Test
    void resize_invalidContent_throwException(@TempDir Path tempDir) throws Exception {
        var pathToImage = Files.write(tempDir.resolve("test.jpg"), "invalid content".getBytes());

        // act/assert
        assertThrows(IllegalArgumentException.class, () -> resizer.resize(pathToImage, SMALL));
    }

    private BufferedImage readImage(byte[] data) throws IOException {
        try (var inputStream = new ByteArrayInputStream(data)) {
            return ImageIO.read(inputStream);
        }
    }
}
