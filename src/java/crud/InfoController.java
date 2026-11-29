package crud;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    public record Info(String studentId, String applicationName, String version) {
    }

    private final Info info;

    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${spring.application.name}") String applicationName,
                          @Value("${app.version}") String version) {
        this.info = new Info(studentId, applicationName, version);
    }

    @GetMapping("/api/info")
    public Info info() {
        return info;
    }
}
