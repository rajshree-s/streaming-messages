package fakePost.consumer;

import fakePost.serializers.Email;
import fakePost.serializers.EmailDeserializerService;
import fakePost.storage.MinioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
class Consumer {

    private static final Logger logger = LoggerFactory.getLogger(Consumer.class);

    private final MinioService minioService;
    private final EmailDeserializerService emailDeserializerService;

    public Consumer(MinioService minioService) {
        this.minioService = minioService;
        this.emailDeserializerService = new EmailDeserializerService();
    }

    @KafkaListener(topics = "email-messages", groupId = "email_consumer_group")
    public void emailConsumer(String message) throws Exception {
        logger.info("Received message: {}", message);
        Email email = emailDeserializerService.deserialize(message);
        logger.info("Sender: {} and Body: {}", email.sender(), email.body());
        minioService.storeMessage(email.body(), email.sender(), "email");
        logger.info("Stored email successfully.");
    }
}
