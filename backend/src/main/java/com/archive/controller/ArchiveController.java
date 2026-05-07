package com.archive.controller;

import com.archive.common.PageResult;
import com.archive.common.Result;
import com.archive.dto.ArchiveRequest;
import com.archive.entity.Archive;
import com.archive.service.ArchiveService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/archives")
public class ArchiveController {

    private final ArchiveService archiveService;

    public ArchiveController(ArchiveService archiveService) {
        this.archiveService = archiveService;
    }

    @GetMapping
    public Result<PageResult<Archive>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String securityLevel,
            @RequestParam(required = false) Integer status) {
        return archiveService.list(page, size, title, categoryId, securityLevel, status);
    }

    @GetMapping("/{id}")
    public Result<Archive> getById(@PathVariable Long id) {
        return archiveService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> create(@RequestPart("data") ArchiveRequest request,
                               @RequestPart(value = "file", required = false) MultipartFile file,
                               Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return archiveService.create(request, file, userId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@PathVariable Long id,
                               @RequestPart("data") ArchiveRequest request,
                               @RequestPart(value = "file", required = false) MultipartFile file) {
        return archiveService.update(id, request, file);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        return archiveService.delete(id);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return archiveService.updateStatus(id, status);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        try {
            Archive archive = archiveService.getById(id).getData();
            if (archive == null || archive.getFileUrl() == null) {
                return ResponseEntity.notFound().build();
            }

            String filePath = archive.getFileUrl().replace("/uploads/", "/app/uploads/");
            Path path = Paths.get(filePath);
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String encodedFileName = URLEncoder.encode(archive.getFileName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
