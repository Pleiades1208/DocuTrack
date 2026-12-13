package com.docutrack.docutrack.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentInfo {

    private final String bankName;
    private final String accountName;
    private final String accountNumber;
    private final String note;

    public PaymentInfo(@Value("${app.payment.bank-name:Not set}") String bankName,
                       @Value("${app.payment.account-name:Not set}") String accountName,
                       @Value("${app.payment.account-number:Not set}") String accountNumber,
                       @Value("${app.payment.note:}") String note) {
        this.bankName = bankName;
        this.accountName = accountName;
        this.accountNumber = accountNumber;
        this.note = note;
    }

    public String getBankName() { return bankName; }
    public String getAccountName() { return accountName; }
    public String getAccountNumber() { return accountNumber; }
    public String getNote() { return note; }
}