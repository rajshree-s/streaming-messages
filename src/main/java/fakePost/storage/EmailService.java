package fakePost.storage;

import fakePost.repository.MinioRepository;
import fakePost.serializers.Email;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final MinioRepository minioRepository;
    private final MessageIndexService messageIndexService;

    public EmailService(MinioRepository minioRepository, MessageIndexService messageIndexService) {
        this.minioRepository = minioRepository;
        this.messageIndexService = messageIndexService;
    }

    public String storeMail(String rawMessage, Email email, String messageType) {
        UUID id = UUID.randomUUID();
        String sender = email.sender();
        String recipient = email.recipient();
        String objectName = messageType + "/" + sender + "/" + id;
        Integer messageLength = rawMessage.length();

        ByteArrayInputStream bais = new ByteArrayInputStream(rawMessage.getBytes(StandardCharsets.UTF_8));
        Integer indexId = messageIndexService.saveMessageIndex(
                sender,
                recipient,
                minioRepository.saveMessage(objectName, bais, messageLength)
        );
        logger.info("Message stored with : {}", indexId);
        return objectName;
    }

    public List<String> searchMail(String senderEmail) {
        String prefix = "email" + "/" + senderEmail;
        logger.info("Trying to find message: {}", prefix);
        return minioRepository.fetchObjectList(prefix);
    }
}

