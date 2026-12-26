package com.example.exam.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/upload")
public class FileUploadController {

    private static final String UPLOAD_DIR = "uploads/drawings/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @PostMapping("/drawing")
    @ResponseBody
    public ResponseEntity<?> uploadDrawing(@RequestParam("files") MultipartFile[] files,
                                           HttpServletRequest request) {
        System.out.println("=== File Upload Request Received ===");
        System.out.println("Files count: " + (files != null ? files.length : 0));
        
        List<String> uploadedUrls = new ArrayList<>();
        
        try {
            if (files == null || files.length == 0) {
                System.out.println("No files received!");
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "没有接收到文件");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            // 获取应用根目录
            String realPath = request.getServletContext().getRealPath("/");
            if (realPath == null) {
                // 开发环境可能返回 null
                realPath = request.getServletContext().getRealPath("");
            }
            if (realPath == null) {
                throw new IOException("无法获取应用根目录");
            }
            
            System.out.println("Real path: " + realPath);
            
            Path uploadPath = Paths.get(realPath, UPLOAD_DIR);
            System.out.println("Upload path: " + uploadPath.toAbsolutePath());
            System.out.println("Upload path exists: " + Files.exists(uploadPath));
            
            // 创建目录
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("Created upload directory: " + uploadPath.toAbsolutePath());
            }
            
            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    System.out.println("Skipping empty file");
                    continue;
                }
                
                System.out.println("Processing file: " + file.getOriginalFilename());
                System.out.println("File size: " + file.getSize() + " bytes");
                System.out.println("Content type: " + file.getContentType());
                
                // 验证文件大小
                if (file.getSize() > MAX_FILE_SIZE) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", "文件大小超过限制(5MB): " + file.getOriginalFilename()));
                }
                
                // 验证文件类型
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", "只支持图片格式: " + file.getOriginalFilename()));
                }
                
                // 生成唯一文件名
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : ".jpg";
                String filename = UUID.randomUUID().toString() + extension;
                
                // 保存文件
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath);
                
                System.out.println("File saved to: " + filePath.toAbsolutePath());
                System.out.println("File exists after save: " + Files.exists(filePath));
                System.out.println("File size after save: " + Files.size(filePath) + " bytes");
                
                // 生成访问URL
                String fileUrl = request.getContextPath() + "/" + UPLOAD_DIR + filename;
                uploadedUrls.add(fileUrl);
                System.out.println("File uploaded successfully: " + fileUrl);
                System.out.println("Full URL would be: " + request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + fileUrl);
            }
            
            System.out.println("Total files uploaded: " + uploadedUrls.size());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("urls", uploadedUrls);
            
            System.out.println("Returning success response");
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            System.err.println("=== File Upload Error ===");
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "文件上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        } catch (Exception e) {
            System.err.println("=== Unexpected Error ===");
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "未知错误: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
