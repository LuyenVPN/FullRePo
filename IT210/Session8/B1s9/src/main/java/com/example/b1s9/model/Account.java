package com.example.b1s9.model;

public class Account {
    private Long id;
    private String fullName;
    private String username;
    private String password;

    public Account() {
    }

    public Account(Long id, String password, String username, String fullName) {
        this.id = id;
        this.password = password;
        this.username = username;
        this.fullName = fullName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
