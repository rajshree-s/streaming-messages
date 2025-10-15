package fakePost.search;


import fakePost.storage.EmailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class Controller {

    private final EmailService emailService;

    public Controller(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/search/{sender}")
    public List<String> greetMessage(@PathVariable String sender) {
        return emailService.searchMail(sender);
    }
}
