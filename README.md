# Blog

## This is a wip

- I need to get a setup for database migration
- There was a suggestion on makeing an "Application" that uses the file and db service. I need to further explore.
- Need to sort out testing. This is a test bed for testing...
## Weekly goal

md to html on click of link.

## Database

The app uses embedded, file-backed H2 with Spring Boot JDBC. Run `./mvnw spring-boot:run` from the project root. On startup, Spring Boot creates `data/blog.mv.db` and initializes the schema and demo row without duplicating the row on restarts.

To build from the current checkout and start a fresh container at `http://localhost:8080`, run:

```sh
make run-docker
```

`make build-docker` builds `nextbubble-blog:latest` without starting it and exports test reports to `target/docker/surefire-reports/`. Use `nextbubble-blog:latest`, not the old `build-example:latest` tag. Rebuilding an image does not update an existing container: stop the old instance and create a new one rather than restarting it. The `nextbubble-blog-data` volume preserves `/data/blog.mv.db` across container replacements.

Override the location with `SPRING_DATASOURCE_URL` if needed. Use one running app instance per database file. Uploaded files are stored separately; see [file upload configuration](FILE_UPLOAD_CONFIGURATION.md).