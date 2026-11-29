package crud;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class WebController {

    private final CustomerService service;

    public WebController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String list(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("customers", service.findAll(null));
        return "customers";
    }

    @GetMapping("/customers/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("customer", service.findById(id).orElseGet(Customer::new));
        model.addAttribute("customers", service.findAll(null));
        return "customers";
    }

    @PostMapping("/customers")
    public String save(@Valid @ModelAttribute("customer") Customer customer, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("customers", service.findAll(null));
            return "customers";
        }
        if (customer.getId() == null) {
            service.create(customer);
        } else {
            service.update(customer.getId(), customer);
        }
        return "redirect:/";
    }

    @PostMapping("/customers/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/";
    }
}
