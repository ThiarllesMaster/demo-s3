package com.example.demo_s3.service;

import com.example.demo_s3.model.FileInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;

@Service
public class S3Service {

    private final S3Client s3Client;
    private final String bucketName;

    public S3Service(
            S3Client s3Client,
            @Value("${aws.s3.bucket-name}") String bucketName) {

        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    /**
     * Method developed to upload the files to the Bucket S3
     * @param file
     * @return
     * @throws IOException
     */
    public String uploadFile(MultipartFile file) throws IOException {

        PutObjectRequest request =
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(file.getOriginalFilename())
                        .build();

        s3Client.putObject(
                request,
                RequestBody.fromBytes(file.getBytes()));

        return file.getOriginalFilename();
    }

    /**
     * Method responsible to list the files from the Bucket AWS S3
     * @return {@List FileInfo}
     */
    public List<FileInfo> listFiles() {

        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .build();

        ListObjectsV2Response response = s3Client.listObjectsV2(request);

        return response.contents()
                .stream()
                .map(object -> new FileInfo(
                        object.key(), object.size()
                )).toList();


    }

    /**
     * Method developed to download the file from the AWS S3
     * @param key - Is the path of the file
     * @return the object response
     */
    public ResponseBytes<GetObjectResponse> downloadFile(String key) {

        GetObjectRequest request =
                GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build();

        return s3Client.getObjectAsBytes(request);
    }

    /**
     * Method used to delete the files from the AWS S3
     * @param key the path of the object
     */
    public void deleteFile(String key) {

        DeleteObjectRequest request =
                DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build();

        s3Client.deleteObject(request);
}
}