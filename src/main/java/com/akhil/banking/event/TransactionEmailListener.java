package com.akhil.banking.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.akhil.banking.email.EmailService;

@Component
public class TransactionEmailListener {

    private final EmailService emailService;

    public TransactionEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTransactionCompleted(TransactionCompletedEvent event) {

        String recipient = event.getRecipient();

        if (emailService.isValidEmail(recipient)) {
            emailService.sendEmail(
                    recipient,
                    event.getSubject(),
                    event.getBody()
            );
        } else {
            System.out.println(
                    "Invalid email. Notification skipped: " + recipient
            );
        }
    }
}