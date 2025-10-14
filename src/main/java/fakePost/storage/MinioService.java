package fakePost.storage;

import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import io.minio.messages.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MinioService {

    @Value("${minio.bucket-name}")
    private String bucket;
    private static final Logger logger = LoggerFactory.getLogger(MinioService.class);

    private final MinioClient minioClient;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    private void createBucket(MinioClient minioClient) {
        try{
            if (!checkIfBucketExists()) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating bucket", e);
        }
    }

    public void storeMessage(String message, String sender, String messageType) {
        try {
            createBucket(minioClient);
            String objectName = messageType + "/" + sender + "/" + UUID.randomUUID();
            ByteArrayInputStream bais = new ByteArrayInputStream(message.getBytes(StandardCharsets.UTF_8));
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(bais, message.length(), -1)
                            .contentType("text/plain")
                            .build()
            );
        } catch (MinioException e) {
            throw new RuntimeException("Error storing message in MinIO", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean checkIfBucketExists() {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        } catch (Exception e) {
            throw new RuntimeException("Error checking if bucket exists", e);
        }
    }

    public List<String> findMessagesBySender(String senderEmail) {
        List<String> messages = new ArrayList<>();
        String prefix = "email" + "/" + senderEmail;
        logger.info("Trying to find message: {}", prefix);

        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucket)
                            .prefix(prefix)
                            .recursive(true)
                            .build());
            logger.debug("Results for {} are {}", prefix, results);
            for (Result<Item> result : results) {
                Item item = result.get();
                String objectKey = item.objectName();
                logger.debug("Found object: {}", objectKey);
                String content = getMessageUrl(objectKey);
                logger.debug("Found content: {}", content);
                if (content != null) {
                    messages.add(content);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error searching and retrieving messages by sender.", e);
        }
        return messages;
    }

    private String getMessageUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .method(Method.GET)
                            .build());
        } catch (MinioException e) {
            throw new RuntimeException("Error generating presigned URL", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

