package xyz.nextbubble.blog.domains.admin;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import xyz.nextbubble.blog.domains.system.FileMetadata;
import xyz.nextbubble.blog.domains.system.LocalFileService;

@Service
public class AdminService {
    @Autowired
    JdbcTemplate template;
    
    @Autowired
    LocalFileService mount;

    Logger logger = LoggerFactory.getLogger(AdminController.class);

    public List<AdminSearchResult> getNewest() {
        var rows = template.queryForList("select * from blogs order by uploaded_date desc limit 10 ");
        var bs = new ArrayList<AdminSearchResult>();
        for (var row : rows) {
            var uploadInstant = (Integer) row.get("uploaded_date");
            var b = new AdminSearchResult((Integer) row.get("id"), (String) row.get("title"), (String) row.get("slug"),
                    (String) row.get("path"), Instant.ofEpochSecond(uploadInstant));
            bs.add(b);
        }
        return bs;
    }

    public FileMetadata addPost(String title, String slug, MultipartFile file) throws AdminServiceException {
        if (file.isEmpty()) {
            throw new AdminServiceException("Empty file upload failed");
        }

        try {
            //TODO: handle the fail rollback
           return mount.store(file.getOriginalFilename(), file.getInputStream());
        } catch (IllegalArgumentException | SecurityException | IOException e) {
            throw new AdminServiceException("There was an issue with the upload volume");
        }
    }
}
