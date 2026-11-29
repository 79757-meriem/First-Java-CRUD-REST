package crud;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatisticsController {

    public record Statistics(long totalCustomers, String contributorStudentId) {
    }

    private static final String CONTRIBUTOR_STUDENT_ID = "79726";

    private final CustomerService service;

    public StatisticsController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/api/customers/statistics")
    public Statistics statistics() {
        return new Statistics(service.count(), CONTRIBUTOR_STUDENT_ID);
    }
}
