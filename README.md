# Blog

## This is a wip

- I need to get a setup for database migration
- The docker file does not seem to be working 
- There was a suggestion on makeing an "Application" that uses the file and db service. I need to further explore.
- Need to sort out testing. This is a test bed for testing...
## Weekly goal

md to html on click of link.

## Database

The app uses embedded, file-backed H2 with Spring Boot JDBC. Run `./mvnw spring-boot:run` from the project root. On startup, Spring Boot creates `data/blog.mv.db` and initializes the schema and demo row without duplicating the row on restarts.

In Docker, the database lives at `/data/blog.mv.db`. Reuse a named volume to keep it when replacing a container:

```sh
docker build -t nextbubble-blog .
docker run --rm -p 8080:8080 -v nextbubble-blog-data:/data nextbubble-blog
```

Override the location with `SPRING_DATASOURCE_URL` if needed. Use one running app instance per database file. Uploaded files are stored separately; see [file upload configuration](FILE_UPLOAD_CONFIGURATION.md).