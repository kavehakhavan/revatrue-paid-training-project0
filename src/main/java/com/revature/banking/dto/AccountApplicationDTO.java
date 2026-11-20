
package com.revature.banking.dto;

import java.sql.Timestamp;

public class AccountApplicationDTO {

    private int applicationId;
    private int userId;
    private String accountType;
    private String status;
    private Timestamp applicationDate;

    public AccountApplicationDTO() {
    }

    public AccountApplicationDTO(int applicationId, int userId,
                                 String accountType, String status,
                                 Timestamp applicationDate) {
        this.applicationId = applicationId;
        this.userId = userId;
        this.accountType = accountType;
        this.status = status;
        this.applicationDate = applicationDate;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(Timestamp applicationDate) {
        this.applicationDate = applicationDate;
    }
}
