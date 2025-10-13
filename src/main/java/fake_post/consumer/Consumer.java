package fake_post.consumer;

import fake_post.storage.MinioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
class Consumer {

    private final MinioService minioService;

    public Consumer(MinioService minioService) {
        this.minioService = minioService;
    }

    @KafkaListener(topics = "email-messages", groupId = "email_consumer_group")
    public void email_consumer(String message) {
        System.out.println("============Email Message Received============");
        System.out.println("Consumed email message: " + message);
        String key = getSenderEmailFromMessage(message);

        minioService.storeMessage(message, key ,"email");
    }

    private String getSenderEmailFromMessage(String senderMail) {
        return senderMail.split(" ")[1];
    }

}
