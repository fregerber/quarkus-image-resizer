package ch.fge.control;

import ch.fge.domain.ImageEntity;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static jakarta.ws.rs.core.Response.Status.BAD_REQUEST;
import static jakarta.ws.rs.core.Response.Status.NOT_FOUND;

@ApplicationScoped
public class ImageService {

    @Inject
    EntityManager em;
    @Inject
    ImageResizer resizer;

    @Transactional
    public ImageDto getByIdAsDto(String id, @Nullable ImageSize size) {
        return Optional.ofNullable(em.find(ImageEntity.class, UUID.fromString(id)))
            .map(entity -> size != null
                ? new ImageDto(entity.getId(), "image/png", resizer.resize(entity.getContent(), size))
                : new ImageDto(entity.getId(), entity.getContentType(), entity.getContent()))
            .orElseThrow(() -> new WebApplicationException(NOT_FOUND));
    }

    @Transactional
    public String save(String fileName, Path path) {
        validate(path);
        try {
            var entity = new ImageEntity()
                .setFileName(fileName)
                .setContentType(URLConnection.guessContentTypeFromName(fileName))
                .setContent(Files.readAllBytes(path));
            em.persist(entity);
            return entity.getId();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image " + fileName, e);
        }
    }

    private void validate(Path path) {
        try (var stream = Files.newInputStream(path)) {
            Optional.ofNullable(ImageIO.read(stream)).orElseThrow();
        } catch (Exception e) {
            throw new WebApplicationException("Is not a valid image", BAD_REQUEST);
        }
    }
}
