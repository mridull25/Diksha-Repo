package com.voting.model;

public class User {
    private String username;
    private String password;
    private String role; // "ADMIN" or "VOTER"
    private boolean hasVoted;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.hasVoted = false;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean hasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }
}
