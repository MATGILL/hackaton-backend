package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.service.CvService;
import io.minio.*;

import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.minio.errors.*;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;


@Service
@AllArgsConstructor
public class CvServiceImpl implements CvService {

    private final Logger logger = Logger.getLogger(CvServiceImpl.class.getName());

    private final String BUCKET_NAME = "employee-cv-pdf";
    private final String NO_SUCH_OBJECT = "NoSuchObject";

    private MinioClient minioClient;

    public void uploadCV(String objectName, InputStream inputStream, String contentType) {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(BUCKET_NAME).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(BUCKET_NAME).build());
            }

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(BUCKET_NAME)
                            .object(objectName)
                            .stream(inputStream, inputStream.available(), -1)
                            .contentType(contentType)
                            .build()
            );
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public InputStream downloadCV(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs
                    .builder()
                    .bucket(BUCKET_NAME)
                    .object(objectName)
                    .build()
            );
        } catch (Exception error) {
            if (error instanceof ErrorResponseException minioError) {
                if (minioError.errorResponse().code().equals(NO_SUCH_OBJECT)) {
                    throw new HttpServerErrorException(HttpStatus.NOT_FOUND);
                }
            }
            throw new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
