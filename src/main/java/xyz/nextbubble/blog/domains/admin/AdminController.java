package xyz.nextbubble.blog.domains.admin;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin")
public class AdminController {
    Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    AdminService service;

    @GetMapping
    public String getAdmin(Model model) {
        return "admin/page";
    }

    @PostMapping("/upload")
    public String blogUpload(@RequestParam("title") String title, @RequestParam("slug") String slug,
            @RequestParam("file") MultipartFile file, Model model) {

        try {
            var fileMetadata = service.addPost(file.getOriginalFilename(), "", file);
            model.addAttribute("name", fileMetadata.name());
            model.addAttribute("size", fileMetadata.size());
            model.addAttribute("path", fileMetadata.path());
            return "admin/upload-success";
        } catch (AdminServiceException e) {
            logger.error("There was an issue with the upload volume");
            model.addAttribute("error_message", e.getMessage());
            return "admin/upload-error";
        }

    }

}
