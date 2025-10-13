package fake_post.consumer;

import fake_post.storage.MinioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
class Consumer {

    @Autowired
    private MinioService minioService;

    @KafkaListener(topics = "email-messages", groupId = "email_consumer_group")
    public void email_consumer(String message) {
        System.out.println("============Email Message Received============");
        System.out.println("Consumed email message: " + message);
        minioService.storeMessage(message, "email");
    }

    @KafkaListener(topics = "slack-messages", groupId = "slack_consumer_group")
    public void slack_consumer(String message) {
        System.out.println("============Slack Message Received============");
        System.out.println("Consumed slack message: " + message);
        minioService.storeMessage(message, "slack");
    }

}
