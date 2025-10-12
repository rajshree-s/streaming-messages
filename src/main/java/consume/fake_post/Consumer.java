package consume.fake_post;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
class Consumer {
    @KafkaListener(topics = "email-messages", groupId = "email_consumer_group")
    public void email_consumer(String message) {
        System.out.println("============Email Message Received============");
        System.out.println("Consumed email message: " + message);
    }

    @KafkaListener(topics = "slack-messages", groupId = "slack_consumer_group")
    public void slack_consumer(String message){
        System.out.println("============Slack Message Received============");
        System.out.println("Consumed slack message: " + message);
    }

}
