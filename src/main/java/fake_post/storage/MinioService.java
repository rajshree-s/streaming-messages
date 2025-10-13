package fake_post.storage;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class MinioService {

    @Value("${minio.bucket-name}")
    private String bucket;

    private final MinioClient minioClient;

    public MinioService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public void storeMessage(String message,String sender, String prefix) {
        try {
            String objectName = prefix + "/" + sender + "/" + UUID.randomUUID();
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
}

