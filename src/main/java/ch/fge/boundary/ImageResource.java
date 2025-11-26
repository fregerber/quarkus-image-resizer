package ch.fge.boundary;

import ch.fge.control.ImageService;
import ch.fge.control.ImageSize;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Path("/images")
public class ImageResource {

    private static final Logger logger = LoggerFactory.getLogger(ImageResource.class);

    @Inject
    ImageService service;

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response get(@PathParam("id") String id, @QueryParam("size") ImageSize size) {
        var image = service.getByIdAsDto(id, size);
        return Response.ok(image.content())
            .header("Content-Type", image.contentType())
            .header("X-Content-Type-Options", "nosniff")
            .build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response upload(@RestForm FileUpload file) {
        logger.info("Uploading file {} from {}", file.fileName(), file.filePath());
        var id = service.save(file.fileName(), file.filePath());
        return Response.created(UriBuilder.fromResource(ImageResource.class).path(id).build()).build();
    }
}
