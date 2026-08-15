package com.example.pos_sys.controllers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/upload")
@Tag(name = "File Upload", description = "Upload product images")
public class UploadController {

    // ថតផ្ទុកឯកសារឡើង (configurable តាម application.properties)
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload product image",
            description = "Uploads an image file and returns its URL. The URL is then used in the product's image field.")
    public Map<String, Object> upload(
            @RequestPart("file")
            @Parameter(description = "Image file to upload",
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE))
            MultipartFile file) {
        // is file empty
        if (file.isEmpty()) {
            return Map.of("status", "Error", "message", "File is empty");
        }
        

        try {
            // just for create folder
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);

            
            // ដាក់ឈ្មោះឯកសារថ្មីជាមួយ UUID ដើម្បីកុំឲ្យមានឈ្មោះដដែល
            String originalFilename = file.getOriginalFilename(); // image.png

            String extension = ""; 

            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                // extension check is hacker file or not
            }
            String filename = UUID.randomUUID() + extension; // AHqeweryuabaeqwd.png // sfsdfeqwj.png

            Path target = dir.resolve(filename);

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String url = "/uploads/" + filename;
            return Map.of("status", "Success", "data", Map.of("url", url, "filename", filename));
        } catch (IOException e) {
            return Map.of("status", "Error", "message", "Failed to upload file: " + e.getMessage());
        }
    }
}
