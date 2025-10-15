package fakePost.consumer;

import fakePost.serializers.Email;
import fakePost.serializers.EmailDeserializerService;
import fakePost.storage.MessageIndexService;
import fakePost.storage.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
class Consumer {

    private static final Logger logger = LoggerFactory.getLogger(Consumer.class);

    private final EmailService emailService;
    private final EmailDeserializerService emailDeserializerService;

    public Consumer(EmailService emailService, EmailDeserializerService emailDeserializerService, MessageIndexService messageIndexService) {
        this.emailService = emailService;
        this.emailDeserializerService = emailDeserializerService;
    }

    @KafkaListener(topics = "email-messages", groupId = "email_consumer_group")
    public void emailConsumer(String message) throws Exception {
        logger.info("Received message: {}", message);
        Email email = emailDeserializerService.deserialize(message);

        logger.info("Sender: {} and Receiver: {}", email.sender(), email.recipient());
        String id = emailService.storeMail(message, email, "email");

        logger.info("Message stored with : {}", id);
    }
}
