package fakePost.DTO;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Properties;


import jakarta.mail.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailDeserializerService {
    private static final Logger logger = LoggerFactory.getLogger(EmailDeserializerService.class);

    public Email deserialize(String rawEmailContent) throws Exception {
        Properties props = new Properties();
        Session session = Session.getDefaultInstance(props, null);

        InputStream emailStream = new ByteArrayInputStream(rawEmailContent.getBytes());
        MimeMessage message = new MimeMessage(session, emailStream);

        String sender = getFirstAddress(message.getFrom());
        String receiver = getFirstAddress(message.getRecipients(Message.RecipientType.TO));

        String bodyText = getMessageBody(message);

        return new Email(sender, receiver, bodyText);
    }


    private String getFirstAddress(Address[] addresses) {
        if (addresses != null && addresses.length > 0) {
            if (addresses[0] instanceof InternetAddress) {
                return ((InternetAddress) addresses[0]).getAddress();
            }
            return addresses[0].toString();
        }
        return null;
    }

    private String getMessageBody(MimeMessage message) throws Exception {
        Object content = message.getContent();

        if (content instanceof String) {
            return (String) content;
        } else if (content instanceof Multipart) {
            Multipart multipart = (Multipart) content;
            StringBuilder textBody = new StringBuilder();
            String htmlBody = null;

            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);

                if (bodyPart.isMimeType("text/plain")) {
                    textBody.append(bodyPart.getContent()).append("\n");
                } else if (bodyPart.isMimeType("text/html")) {
                    if (htmlBody == null) {
                        htmlBody = (String) bodyPart.getContent();
                    }
                }else {
                    logger.error("Unsupported MIME type: ");
                }
            }

            if (textBody.length() > 0) {
                return textBody.toString().trim();
            } else if (htmlBody != null) {
                return htmlBody;
            }
        }
        return null;
    }
}
