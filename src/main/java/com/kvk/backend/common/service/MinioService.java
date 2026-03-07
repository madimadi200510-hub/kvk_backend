package com.kvk.backend.common.service;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import com.kvk.backend.exception.InputException;
import com.kvk.backend.common.entity.MinioFile;
import com.kvk.backend.common.repository.MinioFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioService {

    private final MinioClient minioClient;
    private final MinioFileRepository minioFileRepository;

    @Value("${minio.public-bucket}")
    private String publicBucket;

    @Value("${minio.private-bucket}")
    private String privateBucket;

    @Value("${minio.url}")
    private String minioUrl;

    @PostConstruct
    public void init() {
        initBucket(publicBucket, true);
        initBucket(privateBucket, false);
    }

    private void initBucket(String bucketName, boolean isPublic) {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                log.info("Creating MinIO bucket: {}", bucketName);
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());

                if (isPublic) {
                    String policy = "{\n" +
                            "    \"Version\": \"2012-10-17\",\n" +
                            "    \"Statement\": [\n" +
                            "        {\n" +
                            "            \"Action\": [\"s3:GetObject\"],\n" +
                            "            \"Effect\": \"Allow\",\n" +
                            "            \"Principal\": {\"AWS\": [\"*\"]},\n" +
                            "            \"Resource\": [\"arn:aws:s3:::" + bucketName + "/*\"]\n" +
                            "        }\n" +
                            "    ]\n" +
                            "}";
                    minioClient.setBucketPolicy(
                            SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
                    log.info("Set public read policy for bucket: {}", bucketName);
                }
            }
        } catch (Exception e) {
            log.error("Failed to initialize MinIO bucket {}: {}", bucketName, e.getMessage());
        }
    }

    public MinioFile save(MinioFile minioFile) {
        return minioFileRepository.save(minioFile);
    }

    public MinioFile findById(Long id) {
        return minioFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));
    }

    @Transactional
    public void deleteFile(Long fileId, UUID requestingUserId) {
        MinioFile file = findById(fileId);
        if (!file.getUserId().equals(requestingUserId)) {
            throw new RuntimeException("Access denied");
        }

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(file.getBucketName())
                            .object(file.getObjectKey())
                            .build());
            minioFileRepository.delete(file);
        } catch (Exception e) {
            log.error("Error deleting file from MinIO: {}", e.getMessage());
            throw new RuntimeException("Could not delete file from MinIO");
        }
    }

    @Transactional
    public MinioFile initUpload(UUID userId, String contentType, String fileName, Long fileSize,
            MinioFile.AccessControl accessControl) {
        String bucket = (accessControl == MinioFile.AccessControl.PUBLIC) ? publicBucket : privateBucket;
        String objectKey = UUID.randomUUID().toString() + "_" + fileName;

        MinioFile minioFile = new MinioFile();
        minioFile.setUserId(userId);
        minioFile.setBucketName(bucket);
        minioFile.setObjectKey(objectKey);
        minioFile.setContentType(contentType);
        minioFile.setSize(fileSize);
        minioFile.setOriginalFilename(fileName);
        minioFile.setAccessControl(accessControl);
        minioFile.setUploadStatus(MinioFile.UploadStatus.UPLOADING);

        return minioFileRepository.save(minioFile);
    }

    public String generatePresignedUploadUrl(String objectKey, String bucket, String contentType)
            throws InputException {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucket)
                            .object(objectKey)
                            .expiry(15, TimeUnit.MINUTES)
                            .build());
        } catch (Exception e) {
            log.error("Error generating presigned upload URL: {}", e.getMessage());
            throw new InputException("error_generating_upload_url");
        }
    }

    public String getFileUrl(MinioFile file) throws InputException {
        if (file.getAccessControl() == MinioFile.AccessControl.PUBLIC) {
            // Non-expiring URL for public files
            return String.format("%s/%s/%s", minioUrl, file.getBucketName(), file.getObjectKey());
        } else {
            // Presigned URL for private files
            return generatePresignedDownloadUrl(file.getObjectKey(), file.getBucketName());
        }
    }

    public String generatePresignedDownloadUrl(String objectKey, String bucket) throws InputException {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(objectKey)
                            .expiry(1, TimeUnit.HOURS)
                            .build());
        } catch (Exception e) {
            log.error("Error generating presigned download URL: {}", e.getMessage());
            throw new InputException("error_generating_download_url");
        }
    }

    @Transactional
    public MinioFile completeUpload(Long fileId) {
        MinioFile file = findById(fileId);
        file.setUploadStatus(MinioFile.UploadStatus.COMPLETE);
        return minioFileRepository.save(file);
    }
}
