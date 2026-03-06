package com.servicewhale.agenthubmiddleware.service;

public interface EmailService {
    void sendOneTimePasswordEmail(String toEmail, String contractorName, String oneTimePassword);
}
