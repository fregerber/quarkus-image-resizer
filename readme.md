# Quarkus image resizer

Can upload images, store them to the database and download them in different sizes. Uses Java AWT to resize the images.

## Usage

Start the postgres db service from [docker-compose.yml](docker-compose.yml)

### Links

* Index: [http://localhost:8080](http://localhost:8080)
* Swagger API: [http://localhost:8080/q/swagger-ui](http://localhost:8080/q/swagger-ui)

## Alternatives

* Use Vector graphics
* Use _java.sql.Clob_ instead of bye[]. Clob supports streaming to read and write to the entity
* Use the file system to store large files

The following method is using an _StreamingOutput_ for the download

```java

@GET
@Path("{id}")
@Produces(MediaType.APPLICATION_OCTET_STREAM)
public Response get(@PathParam("id") String id) {
    StreamingOutput stream = output -> service.streamById(id, output);
    return Response.ok(stream)
        .header("Content-Type", "image/png")
        .header("X-Content-Type-Options", "nosniff")
        .build();
}
```

## Docker

```shell script
# Create application 
./gradlew clean build
# Build image and start container
docker-compose up --build -d
# Stop container and remove volumes
docker-compose down --volumes
```
