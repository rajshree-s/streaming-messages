package fakePost.consumer;

import fakePost.DTO.Email;
import fakePost.DTO.EmailDeserializerService;
import fakePost.service.MinioService;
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

//    @KafkaListener(topics = "slack-messages", groupId = "slack_consumer_group")
//    public void slack_consumer(String message) {
//        logger.info("============Slack Message Received============");
//        logger.info("Consumed slack message: {}", message);
//
//        String key = getSenderEmailFromMessage(message);
//
//        minioService.storeMessage(message, key ,"email");
//    }
}
