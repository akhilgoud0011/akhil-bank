package com.akhil.banking.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.akhil.banking.entity.Customer;
import com.akhil.banking.repository.*;
@Service
public class CustomerService {
 @Autowired 
 private CustomerRepository customerRepository;
 public boolean emailExists(String email) {
	    return customerRepository.findByEmail(email).isPresent();
	}
 @Autowired
 private PasswordEncoder passwordEncoder;
 public Customer saveCustomer(Customer customer) {
	    customer.setPassword(
	        passwordEncoder.encode(customer.getPassword())
	    );

	    return customerRepository.save(customer);
	}
 public Customer getCustomerByEmail(String email) {
	    return customerRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("Customer not found"));
	}
}
