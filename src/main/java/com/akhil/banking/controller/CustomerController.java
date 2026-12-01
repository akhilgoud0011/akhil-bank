
package com.akhil.banking.controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
import com.akhil.banking.entity.Customer;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import java.security.Principal;
import com.akhil.banking.service.CustomerService;
import com.akhil.banking.service.AccountService;
@Controller
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private AccountService accountService;
    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }
    
    @PostMapping("/register")
    public String registerCustomer(
            @ModelAttribute Customer customer, Model model) {

        if (customerService.emailExists(customer.getEmail())) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        Customer savedCustomer = customerService.saveCustomer(customer);

        accountService.createAccount(savedCustomer);

        return "redirect:/register?success";
    }
    
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
    @GetMapping("/dashboard")
    public String showDashboard(Principal principal, Model model) {

        Customer customer = customerService.getCustomerByEmail(
            principal.getName()
        );

        model.addAttribute("customer", customer);

        model.addAttribute(
            "accounts",
            accountService.getAccountsByCustomer(customer.getId())
        );

        return "dashboard";
    }
    
}
