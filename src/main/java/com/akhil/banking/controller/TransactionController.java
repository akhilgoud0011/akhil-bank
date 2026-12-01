
package com.akhil.banking.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import com.akhil.banking.entity.Transaction;
import com.akhil.banking.entity.Account;
import com.akhil.banking.entity.Customer;
import com.akhil.banking.service.AccountService;
import com.akhil.banking.service.CustomerService;
import com.akhil.banking.service.TransactionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.akhil.banking.pdf.StatementPdfGenerator;
import com.akhil.banking.pdf.TransferReceiptPdfGenerator;
import com.akhil.banking.entity.Transaction;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;

@Controller
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AccountService accountService;

    @GetMapping("/deposit")
    public String showDepositPage() {
        return "deposit";
    }


@PostMapping("/deposit")
public String processDeposit(
        @RequestParam("amount") BigDecimal amount,
        @RequestParam("idempotencyKey") String idempotencyKey,
        Principal principal,
        RedirectAttributes redirectAttributes) {

    try {
        Customer customer =
                customerService.getCustomerByEmail(principal.getName());

        List<Account> accounts =
                accountService.getAccountsByCustomer(customer.getId());

        if (accounts.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "No bank account found.");
            return "redirect:/dashboard";
        }

        Account account = accounts.get(0);

        Transaction transaction = transactionService.deposit(
                account.getId(),
                amount,
                customer.getId(),
                idempotencyKey
        );

        redirectAttributes.addFlashAttribute(
                "transactionType", "DEPOSIT");

        redirectAttributes.addFlashAttribute(
                "amount", transaction.getAmount());

        redirectAttributes.addFlashAttribute(
                "referenceNumber", transaction.getReferenceNumber());

        redirectAttributes.addFlashAttribute(
                "transactionDate", transaction.getTransactionDate());

        return "redirect:/transaction-success";

    } catch (SecurityException e) {
        redirectAttributes.addFlashAttribute(
                "error", "Unauthorized account access.");
        return "redirect:/dashboard";
    }
}



@PostMapping("/withdraw")
public String processWithdrawal(
        @RequestParam("amount") BigDecimal amount,
        @RequestParam("idempotencyKey") String idempotencyKey,
        Principal principal,
        RedirectAttributes redirectAttributes) {

    try {
        Customer customer =
                customerService.getCustomerByEmail(principal.getName());

        List<Account> accounts =
                accountService.getAccountsByCustomer(customer.getId());

        if (accounts.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "No bank account found.");
            return "redirect:/dashboard";
        }

        Account account = accounts.get(0);

        Transaction transaction = transactionService.withdraw(
                account.getId(),
                amount,
                customer.getId(),
                idempotencyKey
        );

        redirectAttributes.addFlashAttribute(
                "transactionType", "WITHDRAWAL");

        redirectAttributes.addFlashAttribute(
                "amount", transaction.getAmount());

        redirectAttributes.addFlashAttribute(
                "referenceNumber", transaction.getReferenceNumber());

        redirectAttributes.addFlashAttribute(
                "transactionDate", transaction.getTransactionDate());

        return "redirect:/transaction-success";

    } catch (SecurityException e) {
        redirectAttributes.addFlashAttribute(
                "error", "Unauthorized account access.");
        return "redirect:/dashboard";

    } catch (IllegalArgumentException e) {
        redirectAttributes.addFlashAttribute(
                "error", "Insufficient balance! Your withdrawal was cancelled.");
        return "redirect:/withdraw";
    }
}


@GetMapping("/withdraw")
public String showWithdrawPage(
        Principal principal,
        Model model) {

    Customer customer =
            customerService.getCustomerByEmail(principal.getName());

    List<Account> accounts =
            accountService.getAccountsByCustomer(customer.getId());

    if (accounts.isEmpty()) {
        return "redirect:/dashboard";
    }

    model.addAttribute("balance", accounts.get(0).getBalance());

    return "withdraw";
}
@GetMapping("/transactions")
public String showTransactions(
        Principal principal,
        Model model) {

    Customer customer =
            customerService.getCustomerByEmail(principal.getName());

    List<Account> accounts =
            accountService.getAccountsByCustomer(customer.getId());

    if (accounts.isEmpty()) {
        return "redirect:/dashboard";
    }

    Account account = accounts.get(0);

    List<Transaction> transactions =
    		transactionService.getTransactionsByAccount(
    			    account.getId(), customer.getId()
    			);

    model.addAttribute("transactions", transactions);

    model.addAttribute("customer", customer);

    return "transactions";
}
@Autowired
private StatementPdfGenerator statementPdfGenerator;
@GetMapping("/transactions/download")
public ResponseEntity<byte[]> downloadStatement(Principal principal) throws Exception {

    Customer customer = customerService.getCustomerByEmail(principal.getName());

    List<Account> accounts =
            accountService.getAccountsByCustomer(customer.getId());

    if (accounts.isEmpty()) {
        return ResponseEntity.notFound().build();
    }

    List<Transaction> transactions =
    		transactionService.getTransactionsByAccount(
    			    accounts.get(0).getId(), customer.getId()
    			);

    byte[] pdf =
            statementPdfGenerator.generateStatement(
                    customer,
                    accounts.get(0),
                    transactions
            );
    System.out.println("PDF SIZE: " + pdf.length + " bytes");
    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=akhil-bank-statement.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
}
@GetMapping("/transfer")
public String showTransferPage(Principal principal, Model model) {

    Customer customer =
            customerService.getCustomerByEmail(principal.getName());

    List<Account> accounts =
            accountService.getAccountsByCustomer(customer.getId());

    if (accounts.isEmpty()) {
        return "redirect:/dashboard";
    }

    model.addAttribute("account", accounts.get(0));

    return "transfer";
}

@PostMapping("/transfer")
public String processTransfer(
        @RequestParam("receiverAccountNumber") String receiverAccountNumber,
        @RequestParam("amount") BigDecimal amount,
        @RequestParam("idempotencyKey") String idempotencyKey,
        Principal principal,
        RedirectAttributes redirectAttributes) {

    try {
        Customer customer =
                customerService.getCustomerByEmail(principal.getName());

        List<Account> accounts =
                accountService.getAccountsByCustomer(customer.getId());

        if (accounts.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "No bank account found.");
            return "redirect:/dashboard";
        }

        Account senderAccount = accounts.get(0);

        Transaction transferTransaction = transactionService.transfer(
                senderAccount.getId(),
                receiverAccountNumber,
                amount,
                customer.getId(),
                idempotencyKey
        );
        redirectAttributes.addFlashAttribute(
                "transactionType", "TRANSFER");

        redirectAttributes.addFlashAttribute(
                "amount", transferTransaction.getAmount());

        redirectAttributes.addFlashAttribute(
                "referenceNumber", transferTransaction.getReferenceNumber());

        redirectAttributes.addFlashAttribute(
                "transactionDate", transferTransaction.getTransactionDate());

        // Preserve the transfer receipt PDF reference
        redirectAttributes.addFlashAttribute(
                "transferReference",
                transferTransaction.getReferenceNumber());

        return "redirect:/transaction-success";

    } catch (SecurityException | IllegalArgumentException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/transfer";
    }
}

@GetMapping("/transfer/receipt")
public ResponseEntity<byte[]> downloadTransferReceipt(
        @RequestParam("reference") String reference,
        Principal principal) throws Exception {

    Customer customer =
            customerService.getCustomerByEmail(principal.getName());

    List<Account> accounts =
            accountService.getAccountsByCustomer(customer.getId());

    if (accounts.isEmpty()) {
        return ResponseEntity.notFound().build();
    }

    Account senderAccount = accounts.get(0);

    Transaction transaction = transactionService
            .getTransferByReference(
                    reference, senderAccount.getId());

    Account receiverAccount =
            transactionService.getReceiverAccountByReference(
                    reference);

    byte[] pdf = transferReceiptPdfGenerator.generateTransferReceipt(
            customer,
            senderAccount,
            receiverAccount,
            transaction);

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=AKHIL_BANK_Transfer_Receipt.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
}
@Autowired
private TransferReceiptPdfGenerator transferReceiptPdfGenerator;


@GetMapping("/transaction-success")
public String showTransactionSuccess(Model model) {

    if (!model.containsAttribute("referenceNumber")) {
        return "redirect:/dashboard";
    }

    return "transaction-success";
}

}
