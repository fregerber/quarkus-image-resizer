package ch.fge.boundary;

import ch.fge.domain.ImageEntity;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
@TestHTTPEndpoint(ImageResource.class)
class ImageResourceTest {

    private static Path pathToImage;

    @Inject
    Flyway flyway;
    @Inject
    EntityManager em;

    @BeforeAll
    static void beforeAll() throws Exception {
        pathToImage = Path.of(Objects.requireNonNull(ImageResourceTest.class.getResource("/sample.jpg")).toURI());
    }

    @BeforeEach
    void beforeEach() {
        flyway.clean();
        flyway.migrate();
    }

    @Test
    void get_sampleEntity_ok() throws Exception {
        var entity = createSampleEntity();

        // act / assert
        given().pathParam("id", entity.getId())
            .when().get("{id}")
            .then()
            .statusCode(200)
            .header("Content-Type", is(entity.getContentType()))
            .body(is(notNullValue()));
    }

    @Test
    void get_unknownId_notFound() {
        // act / assert
        given()
            .when().get("/image/unknown")
            .then().statusCode(404);
    }

    @Test
    void post_sampleImage_entityCreated() throws Exception {
        // act
        var location = given()
            .multiPart("file", "sample.jpg", Files.newInputStream(pathToImage))
            .when().post()
            .then()
            .statusCode(201)
            .header("location", notNullValue())
            .extract()
            .header("Location");

        // assert
        var id = location.substring(location.lastIndexOf('/') + 1);
        assertNotNull(em.find(ImageEntity.class, UUID.fromString(id)));
    }

    @Transactional
    ImageEntity createSampleEntity() throws IOException {
        var entity = new ImageEntity()
            .setFileName("sample.jpg")
            .setContentType("image/jpeg")
            .setContent(Files.readAllBytes(pathToImage));
        em.persist(entity);
        return entity;
    }
}
