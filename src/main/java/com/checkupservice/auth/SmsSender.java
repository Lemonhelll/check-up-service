package com.checkupservice.auth;

public interface SmsSender {

    void send(String phone, String message);
}
