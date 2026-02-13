package com.checkupservice.auth;

public interface EmailSender {

    void send(String email, String subject, String body);
}

