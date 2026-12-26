package com.example.exam.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class TestController {

    @GetMapping("/test/uploads")
    @ResponseBody
    public Map<String, Object> testUploads(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String realPath = request.getServletContext().getRealPath("/");
            result.put("realPath", realPath);
            
            Path uploadPath = Paths.get(realPath, "uploads/drawings/");
            result.put("uploadPath", uploadPath.toAbsolutePath().toString());
            result.put("uploadPathExists", Files.exists(uploadPath));
            
            if (Files.exists(uploadPath)) {
                var files = Files.list(uploadPath)
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toList());
                result.put("files", files);
                result.put("fileCount", files.size());
            }
            
            result.put("contextPath", request.getContextPath());
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }
}
