package com.example.demo_s3.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;

@Configuration
public class ConnectionConfig {

    @Bean
    CommandLineRunner testS3(S3Client s3Client) {
        return args -> {
            System.out.println("Ligação ao S3 OK");

            ListObjectsV2Request request =
                    ListObjectsV2Request.builder()
                            .bucket("spring-boot-files-dev-12345")
                            .build();

            ListObjectsV2Response response =
                    s3Client.listObjectsV2(request);

            response.contents()
                    .forEach(obj ->
                            System.out.println(obj.key()));
        };
    }

}
