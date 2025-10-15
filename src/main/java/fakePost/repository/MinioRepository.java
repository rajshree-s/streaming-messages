package fakePost.repository;

import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;


@Repository
public class MinioRepository {

    @Value("${minio.bucket-name}")
    private String bucket;
    private final MinioClient minioClient;
    private static final Logger logger = LoggerFactory.getLogger(MinioRepository.class);

    public MinioRepository(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @SneakyThrows
    public String saveMessage(String objectName, ByteArrayInputStream bias, Integer messageLength) {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .stream(bias, messageLength, -1)
                        .contentType("text/plain")
                        .build()
        );
        return objectName;
    }

    @SneakyThrows
    public List<String> fetchObjectList(String prefix) {
        List<String> messages = new ArrayList<>();

        Iterable<Result<Item>> results = getResults(prefix);

        logger.debug("Results for {} are {}", prefix, results);
        for (Result<Item> result : results) {
            Item item = result.get();
            String objectKey = item.objectName();
            logger.debug("Found object: {}", objectKey);
            String content = this.getMessageUrl(objectKey);
            logger.debug("Found content: {}", content);
            if (content != null) {
                messages.add(content);
            }
        }
        return messages;
    }

    @SneakyThrows
    private Iterable<Result<Item>> getResults(String prefix) {
        return minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucket)
                        .prefix(prefix)
                        .recursive(true)
                        .build());
    }

    @SneakyThrows
    private String getMessageUrl(String objectName) {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .method(Method.GET)
                        .build());
    }

    @SneakyThrows
    private void createBucket(MinioClient minioClient) {
        if (!checkIfBucketExists()) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }

    }

    @SneakyThrows
    private boolean checkIfBucketExists() {
        return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
    }


}
