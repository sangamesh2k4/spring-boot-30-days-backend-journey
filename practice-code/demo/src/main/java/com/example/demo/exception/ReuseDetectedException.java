package com.example.demo.exception; // ⚠️ Make sure this matches your folder structure

public class ReuseDetectedException extends RuntimeException {

    private final String username;

    public ReuseDetectedException(String username) {
        super("REFRESH_TOKEN_REUSE_DETECTED");
        this.username = username;
    }

    // 🚀 This is the method your Controller is looking for!
    public String getUsername() {
        return username;
    }
}