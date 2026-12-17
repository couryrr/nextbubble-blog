package xyz.nextbubble.blog;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import xyz.nextbubble.BuildExampleApplication;
import xyz.nextbubble.blog.domains.admin.AdminSearchResult;
import xyz.nextbubble.blog.domains.admin.AdminService;
import xyz.nextbubble.blog.domains.post.BlogSearchResult;
import xyz.nextbubble.blog.domains.post.BlogService;

class H2PersistenceTest {
    @TempDir
    Path tempDir;

    @Test
    void keepsPostsAndDoesNotDuplicateTheDemoRowOnRestart() {
        var newest = Instant.parse("2040-01-01T00:00:00Z");
        try (var app = start()) {
            var blog = app.getBean(BlogService.class);
            assertThat(blog.getNewest()).singleElement().satisfies(post -> {
                assertThat(post.slug()).isEqualTo("test-1");
                assertThat(post.uploadDate()).isBetween(Instant.now().minusSeconds(60),
                        Instant.now().truncatedTo(ChronoUnit.SECONDS));
            });
            app.getBean(JdbcTemplate.class).update(
                    "insert into blogs (title, slug, path, uploaded_date) values (?, ?, ?, ?)",
                    "Persistent post", "persistent-post", "/posts/persistent.md", newest.getEpochSecond());
        }
        assertThat(tempDir.resolve("data/blog.mv.db")).exists();

        try (var app = start()) {
            assertThat(app.getBean(BlogService.class).getNewest())
                    .extracting(BlogSearchResult::slug).containsExactly("persistent-post", "test-1");
            var results = app.getBean(AdminService.class).getNewest();
            assertThat(results).extracting(AdminSearchResult::slug).containsExactly("persistent-post", "test-1");
            assertThat(results.getFirst().uploadDate()).isEqualTo(newest);
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(BuildExampleApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + tempDir.resolve("data/blog"),
                        "--app.storage.upload-dir=" + tempDir.resolve("uploads"));
    }
}
