package fakePost.storage;

import fakePost.Entity.MessageIndex;
import fakePost.repository.MessageIndexRepository;
import org.springframework.stereotype.Service;

@Service
public class MessageIndexService {

    private final MessageIndexRepository messageIndexRepository;

    public MessageIndexService(MessageIndexRepository messageIndexRepository) {
        this.messageIndexRepository = messageIndexRepository;
    }

    public Integer saveMessageIndex(String sender, String receiver, String objectName) {
        MessageIndex messageIndex = new MessageIndex(null, sender, receiver, objectName);
        messageIndexRepository.save(messageIndex);
        return messageIndex.id();
    }
}
