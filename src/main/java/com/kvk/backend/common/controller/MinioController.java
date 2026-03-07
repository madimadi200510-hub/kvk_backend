package com.kvk.backend.common.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.common.entity.MinioFile;
import com.kvk.backend.common.service.MinioService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@Tag(name = "MinIO", description = "Common file management endpoints")
@RestController
@RequestMapping("/api/common/minio")
@RequiredArgsConstructor
public class MinioController {

    private final MinioService minioService;

    @PostMapping("/init-upload")
    @Operation(summary = "Initialize file upload", description = "Creates file record and returns presigned upload URL")
    public ResponseEntity<Map<String, Object>> initUpload(
            @RequestBody UploadInitRequest request,
            @AuthenticationPrincipal UserDetails userDetails) throws InputException {

        UUID userId = UUID.fromString(userDetails.getUsername());

        MinioFile file = minioService.initUpload(
                userId,
                request.getContentType(),
                request.getFileName(),
                request.getFileSize(),
                request.getAccessControl());

        String uploadUrl = minioService.generatePresignedUploadUrl(
                file.getObjectKey(),
                file.getBucketName(),
                file.getContentType());

        return ResponseEntity.ok(Map.of(
                "fileId", file.getId(),
                "uploadUrl", uploadUrl,
                "objectKey", file.getObjectKey()));
    }

    @PostMapping("/complete-upload")
    @Operation(summary = "Complete file upload", description = "Marks file as uploaded and returns public/private URL")
    public ResponseEntity<Map<String, Object>> completeUpload(@RequestParam Long fileId) throws InputException {
        MinioFile file = minioService.completeUpload(fileId);
        String downloadUrl = minioService.getFileUrl(file);

        return ResponseEntity.ok(Map.of(
                "fileId", file.getId(),
                "status", file.getUploadStatus(),
                "url", downloadUrl));
    }

    @GetMapping("/init-download/{fileId}")
    @Operation(summary = "Initialize file download", description = "Returns download URL for a file (presigned if private)")
    public ResponseEntity<Map<String, Object>> initDownload(@PathVariable Long fileId) throws InputException {
        MinioFile file = minioService.findById(fileId);
        String downloadUrl = minioService.getFileUrl(file);

        return ResponseEntity.ok(Map.of(
                "fileId", file.getId(),
                "url", downloadUrl,
                "originalFilename", file.getOriginalFilename()));
    }

    @Data
    public static class UploadInitRequest {
        private String fileName;
        private String contentType;
        private Long fileSize;
        private MinioFile.AccessControl accessControl;
    }
}
