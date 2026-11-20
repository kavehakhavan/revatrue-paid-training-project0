
package com.revature.banking.dto;

import java.math.BigDecimal;

public class AccountDTO {

    private int accountId;
    private int userId;
    private int applicationId;
    private String accountNumber;
    private String accountType;
    private BigDecimal balance;
    private String status;

    public AccountDTO() {
    }

    public AccountDTO(int accountId, int userId,
                      int applicationId, String accountNumber,
                      String accountType, BigDecimal balance,
                      String status) {
        this.accountId = accountId;
        this.userId = userId;
        this.applicationId = applicationId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
