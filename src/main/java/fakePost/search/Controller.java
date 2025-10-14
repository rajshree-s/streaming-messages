package fakePost.search;


import fakePost.service.MinioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class Controller {

    private final MinioService minioService;

    public Controller(MinioService minioService) {
        this.minioService = minioService;
    }

    @GetMapping("/search/{sender}")
    public List<String> greetMessage(@PathVariable String sender) {
        return minioService.findMessagesBySender(sender);
    }
}
