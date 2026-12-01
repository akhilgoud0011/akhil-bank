package com.akhil.banking.event;

import org.springframework.context.ApplicationEvent;

public class TransactionCompletedEvent extends ApplicationEvent {

    private final String recipient;
    private final String subject;
    private final String body;

    public TransactionCompletedEvent(
            Object source,
            String recipient,
            String subject,
            String body) {

        super(source);
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }
}