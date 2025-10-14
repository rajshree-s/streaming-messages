package fakePost.service;

import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Item;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MinioService {

    @Value("${minio.bucket-name}")
    private String bucket;

    private final MinioClient minioClient;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    private void createBucket(MinioClient minioClient) throws ErrorResponseException, InsufficientDataException, InternalException, InvalidKeyException, InvalidResponseException, IOException, NoSuchAlgorithmException, ServerException, XmlParserException {
        if (!checkIfBucketExists()) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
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

    private boolean checkIfBucketExists() throws ErrorResponseException, InsufficientDataException, InternalException, InvalidKeyException, InvalidResponseException, IOException, NoSuchAlgorithmException, ServerException, XmlParserException {
        return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
    }

    public String retrieveMessage(String objectKey) {
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectKey)
                        .build())) {

            return IOUtils.toString(stream, "StandardCharsets.UTF_8");

        } catch (io.minio.errors.ErrorResponseException e) {
            if (e.response().code() == 404) {
                return null;
            }
            throw new RuntimeException("MinIO error during retrieval: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error retrieving message from MinIO", e);
        }
    }

    public List<String> findMessagesBySender(String senderEmail) {
        List<String> messages = new ArrayList<>();
        String prefix = "email" + "/" + senderEmail + "/";

        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucket)
                            .prefix(prefix)
                            .recursive(true)
                            .build());

            for (Result<Item> result : results) {
                Item item = result.get();
                String objectKey = item.objectName();

                String content = retrieveMessage(objectKey);
                if (content != null) {
                    messages.add(content);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error searching and retrieving messages by sender.", e);
        }
        return messages;
    }

}

