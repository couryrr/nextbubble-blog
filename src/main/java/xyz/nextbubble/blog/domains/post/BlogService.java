package xyz.nextbubble.blog.domains.post;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class BlogService {
    @Autowired
    JdbcTemplate template;

    public List<BlogSearchResult> getNewest() {
        return template.query("select id, title, slug, path, uploaded_date from blogs order by uploaded_date desc limit 10",
                (row, rowNum) -> new BlogSearchResult(row.getInt("id"), row.getString("title"), row.getString("slug"),
                        row.getString("path"), Instant.ofEpochSecond(row.getLong("uploaded_date"))));
    }
}
