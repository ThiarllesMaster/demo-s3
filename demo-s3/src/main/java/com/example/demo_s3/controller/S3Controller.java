package com.example.demo_s3.controller;

import com.example.demo_s3.model.FileInfo;
import com.example.demo_s3.model.UploadUrlResponse;
import com.example.demo_s3.service.PresignedUrlService;
import com.example.demo_s3.service.S3Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/files")
public class S3Controller {

    private final S3Service s3Service;
    private final PresignedUrlService presignedUrlService;

    public S3Controller(S3Service s3Service, PresignedUrlService presignedUrlService) {

        this.s3Service = s3Service;
        this.presignedUrlService = presignedUrlService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        String fileName = s3Service.uploadFile(file);

        return ResponseEntity.ok(
                "Upload realizado: " + fileName);
    }

    @GetMapping
    public ResponseEntity<List<FileInfo>> listFiesFromS3() {
        return ResponseEntity.status(HttpStatus.OK).body(s3Service.listFiles());
    }

    @GetMapping("/{key}")
    public ResponseEntity<byte[]> download(
            @PathVariable String key) {

        ResponseBytes<GetObjectResponse> response =
                s3Service.downloadFile(key);

        String contentType =
                response.response().contentType();

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(
                                contentType != null
                                        ? contentType
                                        : MediaType.APPLICATION_OCTET_STREAM_VALUE
                        )
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + key + "\""
                )
                .body(response.asByteArray());
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(
            @PathVariable String key) {

        s3Service.deleteFile(key);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload-url")
    public ResponseEntity<UploadUrlResponse> generateUploadUrl(
            @RequestParam String fileName) {

        return ResponseEntity.ok(
                presignedUrlService.generateUploadUrl(fileName)
        );
    }
}