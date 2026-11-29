package crud;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner seed(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("John", "Smith", "john.smith@example.com"));
                repository.save(new Customer("Anna", "Nowak", "anna.nowak@example.com"));
                repository.save(new Customer("Johnny", "Walker", "johnny.walker@example.com"));
            }
        };
    }
}
