package com.akhil.banking.service;

import org.springframework.stereotype.Service;
import com.akhil.banking.email.EmailService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.context.ApplicationEventPublisher;
import com.akhil.banking.event.TransactionCompletedEvent;
import com.akhil.banking.repository.TransactionRepository;
import com.akhil.banking.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.Date;
import com.akhil.banking.entity.IdempotencyRecord;
import java.util.List;
import com.akhil.banking.entity.IdempotencyRecord;
import com.akhil.banking.repository.IdempotencyRecordRepository;
import com.akhil.banking.entity.Transaction;
import com.akhil.banking.entity.Account;
import com.akhil.banking.entity.Transaction;
import java.util.UUID;
import com.akhil.banking.entity.Transaction;
import com.akhil.banking.entity.IdempotencyRecord;
import com.akhil.banking.repository.IdempotencyRecordRepository;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;
    
    @Autowired
    private ApplicationEventPublisher eventPublisher; 
    

@Transactional
public Transaction deposit(
        Long accountId,
        BigDecimal amount,
        Long customerId,
        String idempotencyKey)
{ Transaction existingTransaction = getExistingTransaction(
        idempotencyKey, customerId, accountId, "DEPOSIT");

if (existingTransaction != null) {
    return existingTransaction;
}

    if (!accountRepository.existsByIdAndCustomerId(accountId, customerId)) {
        throw new SecurityException("Unauthorized account access");
    }

    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Deposit amount must be greater than zero");
    }

    Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Account not found"));

    account.setBalance(account.getBalance().add(amount));
    accountRepository.save(account);

    Transaction transaction = new Transaction();
    transaction.setTransactionType("DEPOSIT");
    transaction.setAmount(amount);
    transaction.setTransactionDate(new Date());
    transaction.setAccount(account);
    transaction.setDescription("Money deposited successfully");

    transaction.setReferenceNumber(
            "AKH" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 12).toUpperCase()
    );
    Transaction savedTransaction = transactionRepository.save(transaction);
    IdempotencyRecord record = new IdempotencyRecord();

    record.setIdempotencyKey(idempotencyKey);
    record.setCustomerId(customerId);
    record.setTransactionType("DEPOSIT");
    record.setReferenceNumber(savedTransaction.getReferenceNumber());

    idempotencyRecordRepository.save(record);


String email = account.getCustomer().getEmail();
String name = account.getCustomer().getFullName();



String subject = "AKHIL BANK - Deposit Successful";

String body = emailService.createEmailTemplate(
        name,
        "Deposit Completed Successfully",
        "Your deposit has been credited to your bank account. Please review the transaction details below:",
        "<p><strong>Transaction Type:</strong> Deposit</p>"
        		+ "<p><strong>Account Number:</strong> "
        		+ emailService.maskAccountNumber(account.getAccountNumber()) + "</p>"
        + "<p><strong>Amount Deposited:</strong> Rs. " + amount + "</p>"
        + "<p><strong>Updated Balance:</strong> Rs. " + account.getBalance() + "</p>"
        + "<p><strong>Reference Number:</strong> " + savedTransaction.getReferenceNumber() + "</p>"
        + "<p><strong>Transaction Date:</strong> "
        + savedTransaction.getTransactionDate() + "</p>"
);

eventPublisher.publishEvent(
        new TransactionCompletedEvent(
                this,
                email,
                subject,
                body
        )
);

return savedTransaction;


}
    @Transactional
    public Transaction withdraw(
            Long accountId,
            BigDecimal amount,
            Long customerId,
            String idempotencyKey) {
    	Transaction existingTransaction = getExistingTransaction(
    	        idempotencyKey, customerId, accountId, "WITHDRAWAL");
    	if (existingTransaction != null) {
    	    return existingTransaction;
    	}

        if (!accountRepository.existsByIdAndCustomerId(accountId, customerId)) {
            throw new SecurityException("Unauthorized account access");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setTransactionType("WITHDRAWAL");
        transaction.setAmount(amount);
        transaction.setTransactionDate(new Date());
        transaction.setAccount(account);
        transaction.setDescription("Money withdrawn successfully");

        transaction.setReferenceNumber(
                "AKH" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 12).toUpperCase()
        );

        Transaction savedTransaction = transactionRepository.save(transaction);
        IdempotencyRecord record = new IdempotencyRecord();

        record.setIdempotencyKey(idempotencyKey);
        record.setCustomerId(customerId);
        record.setTransactionType("WITHDRAWAL");
        record.setReferenceNumber(savedTransaction.getReferenceNumber());

        idempotencyRecordRepository.save(record);

String email = account.getCustomer().getEmail();
String name = account.getCustomer().getFullName();

String subject = "AKHIL BANK - Withdrawal Successful";

String body = emailService.createEmailTemplate(
        name,
        "Withdrawal Completed Successfully",
        "Your withdrawal has been processed successfully. Please review the transaction details below:",
        "<p><strong>Transaction Type:</strong> Withdrawal</p>"
        		+ "<p><strong>Account Number:</strong> "
        		+ emailService.maskAccountNumber(account.getAccountNumber()) + "</p>"
        + "<p><strong>Amount Withdrawn:</strong> Rs. " + amount + "</p>"
        + "<p><strong>Remaining Balance:</strong> Rs. " + account.getBalance() + "</p>"
        + "<p><strong>Reference Number:</strong> " + savedTransaction.getReferenceNumber() + "</p>"
        + "<p><strong>Transaction Date:</strong> "
        + savedTransaction.getTransactionDate() + "</p>"
);

eventPublisher.publishEvent(
        new TransactionCompletedEvent(
                this,
                email,
                subject,
                body
        )
);
return savedTransaction;

    }
    	
    	public List<Transaction> getTransactionsByAccount(Long accountId, Long customerId) {

    	    if (!accountRepository.existsByIdAndCustomerId(accountId, customerId)) {
    	        throw new SecurityException("Unauthorized account access");
    	    }

    	    return transactionRepository
    	            .findByAccount_IdOrderByTransactionDateDesc(accountId);
    	}
    	@Transactional
    	public Transaction transfer(
    	        Long senderAccountId,
    	        String receiverAccountNumber,
    	        BigDecimal amount,
    	        Long customerId,
    	        String idempotencyKey) {
    		Transaction existingTransaction = getExistingTransaction(
    		        idempotencyKey, customerId, senderAccountId, "TRANSFER");

    		if (existingTransaction != null) {
    		    return existingTransaction;
    		}
    	    // Validate sender ownership
    	    if (!accountRepository.existsByIdAndCustomerId(
    	            senderAccountId, customerId)) {
    	        throw new SecurityException("Unauthorized account access");
    	    }

    	    // Validate amount
    	    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
    	        throw new IllegalArgumentException("Transfer amount must be greater than zero");
    	    }

    	    // Find sender account
    	    Account sender = accountRepository.findById(senderAccountId)
    	            .orElseThrow(() -> new RuntimeException("Sender account not found"));

    	    // Find receiver account
    	    Account receiver = accountRepository.findByAccountNumber(receiverAccountNumber)
    	            .orElseThrow(() -> new IllegalArgumentException("Receiver account not found"));

    	    // Prevent self-transfer
    	    if (sender.getId().equals(receiver.getId())) {
    	        throw new IllegalArgumentException("Cannot transfer money to your own account");
    	    }

    	    // Check balance
    	    if (sender.getBalance().compareTo(amount) < 0) {
    	        throw new IllegalArgumentException("Insufficient balance");
    	    }

    	    // Update balances
    	    sender.setBalance(sender.getBalance().subtract(amount));
    	    receiver.setBalance(receiver.getBalance().add(amount));

    	    accountRepository.save(sender);
    	    accountRepository.save(receiver);

    	   // Generate unique references for both transaction records
String debitReference = "AKH" + UUID.randomUUID()
        .toString().replace("-", "").substring(0, 12).toUpperCase();

String creditReference = "AKH" + UUID.randomUUID()
        .toString().replace("-", "").substring(0, 12).toUpperCase();

    	   // Sender transaction
Transaction debit = new Transaction();
debit.setTransactionType("TRANSFER");
debit.setAmount(amount);
debit.setDescription("Money transferred to account " + receiverAccountNumber);
debit.setReferenceNumber(debitReference);
debit.setTransactionDate(new Date());
debit.setAccount(sender);

// Receiver transaction
Transaction credit = new Transaction();
credit.setTransactionType("DEPOSIT");
credit.setAmount(amount);
credit.setDescription("Money received from account " + sender.getAccountNumber());
credit.setReferenceNumber(creditReference);
credit.setTransactionDate(new Date());
credit.setAccount(receiver);

// Save both transactions
Transaction savedCredit = transactionRepository.save(credit);
Transaction savedDebit = transactionRepository.save(debit);

IdempotencyRecord record = new IdempotencyRecord();

record.setIdempotencyKey(idempotencyKey);
record.setCustomerId(customerId);
record.setTransactionType("TRANSFER");
record.setReferenceNumber(savedDebit.getReferenceNumber());

idempotencyRecordRepository.save(record);;

// Sender email
String senderEmail = sender.getCustomer().getEmail();
String senderName = sender.getCustomer().getFullName();

String senderSubject = "AKHIL BANK - Transfer Successful";


String senderBody = emailService.createEmailTemplate(
        senderName,

"Transfer Completed Successfully",

"Your fund transfer has been processed successfully. Please review the transaction details below:",

"<p><b>Amount Transferred:</b> Rs. " + amount + "</p>"
+ "<p><b>From Account:</b> "
+ emailService.maskAccountNumber(sender.getAccountNumber()) + "</p>"
+ "<p><b>To Account:</b> "
+ emailService.maskAccountNumber(receiver.getAccountNumber()) + "</p>"
+ "<p><b>Remaining Balance:</b> Rs. " + sender.getBalance() + "</p>"
+ "<p><b>Reference Number:</b> " + debitReference + "</p>"
+ "<p><strong>Transaction Date:</strong> "
+ savedDebit.getTransactionDate() + "</p>"
);



if (emailService.isValidEmail(senderEmail)) {

   

	eventPublisher.publishEvent(
	        new TransactionCompletedEvent(
	                this,
	                senderEmail,
	                senderSubject,
	                senderBody
	        )
	);

   
} else {
    System.out.println("Sender email is invalid. Notification not sent.");
}


// Receiver email
String receiverEmail = receiver.getCustomer().getEmail();
String receiverName = receiver.getCustomer().getFullName();

String receiverSubject = "AKHIL BANK - Money Received";


String receiverBody = emailService.createEmailTemplate(
        receiverName,
        "Money Received Successfully",

"Your fund transfer has been processed successfully. Please review the transaction details below:",

"<p><b>Amount Transferred:</b> Rs. " + amount + "</p>"
+ "<p><b>From Account:</b> "
+ emailService.maskAccountNumber(sender.getAccountNumber()) + "</p>"
+ "<p><b>To Account:</b> "
+ emailService.maskAccountNumber(receiver.getAccountNumber()) + "</p>"
+ "<p><b>Updated Balance:</b> Rs. " + receiver.getBalance() + "</p>"
+ "<p><b>Reference Number:</b> " + creditReference + "</p>"
+ "<p><strong>Transaction Date:</strong> "
+ savedDebit.getTransactionDate() + "</p>"
);


if (emailService.isValidEmail(receiverEmail)) {

	eventPublisher.publishEvent(
	        new TransactionCompletedEvent(
	                this,
	                receiverEmail,
	                receiverSubject,
	                receiverBody
	        )
	);

} else {
    System.out.println(
            "Receiver email is invalid. Notification not sent: "
            + receiverEmail
    );
}

return savedDebit;

    	}
    	public Account getReceiverAccountByReference(String reference) {

    	    Transaction receiverTransaction = transactionRepository
    	            .findByReferenceNumberAndTransactionType(
    	                    reference, "DEPOSIT")
    	            .orElseThrow(() ->
    	                    new RuntimeException("Receiver transaction not found"));

    	    return receiverTransaction.getAccount();
    	}
    	public Transaction getTransferByReference(
    	        String reference, Long accountId) {

    	    return transactionRepository
    	            .findByReferenceNumberAndAccount_IdAndTransactionType(
    	                    reference, accountId, "TRANSFER")
    	            .orElseThrow(() ->
    	                    new RuntimeException("Transfer receipt not found"));
    	}
    	@Autowired
    	private EmailService emailService;
    	private void validateIdempotencyKey(String idempotencyKey) {

    	    if (idempotencyKey == null || idempotencyKey.isBlank()) {
    	        throw new IllegalArgumentException(
    	                "Idempotency key is required");
    	    }

    	    if (idempotencyRecordRepository
    	            .existsByIdempotencyKey(idempotencyKey)) {
    	        throw new IllegalArgumentException(
    	                "This transaction request has already been processed");
    	    }
    	}
    	
    	private Transaction getExistingTransaction(
    	        String idempotencyKey,
    	        Long customerId,
    	        Long accountId,
    	        String transactionType) {

    		    if (idempotencyKey == null || idempotencyKey.isBlank()) {
    		        throw new IllegalArgumentException("Idempotency key is required");
    		    }

    		    IdempotencyRecord record = idempotencyRecordRepository
    		            .findByIdempotencyKey(idempotencyKey)
    		            .orElse(null);

    		    if (record == null) {
    		        return null;
    		    }

    		    if (!customerId.equals(record.getCustomerId())) {
    		        throw new SecurityException("Invalid transaction request");
    		    }
    		    
    		    if (!transactionType.equalsIgnoreCase(record.getTransactionType())) {
    		        throw new IllegalArgumentException(
    		                "Idempotency key already used for another transaction type");
    		    }
    		    return transactionRepository
    		            .findByReferenceNumberAndAccount_Id(
    		                    record.getReferenceNumber(), accountId)
    		            .orElseThrow(() -> new IllegalArgumentException(
    		                    "This idempotency key was already used for another transaction"));
    		}
}