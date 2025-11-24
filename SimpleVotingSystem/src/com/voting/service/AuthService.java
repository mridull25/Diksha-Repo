package com.voting.service;

import com.voting.model.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AuthService {

    private List<User> users;
    private Map<String, String> otpStorage;

    public AuthService() {
        this.users = new ArrayList<>();
        this.otpStorage = new HashMap<>();

        // Seed Users
        users.add(new User("admin", "admin123", "ADMIN"));
        users.add(new User("voter1", "pass123", "VOTER"));
        users.add(new User("voter2", "pass123", "VOTER"));
        users.add(new User("voter3", "pass123", "VOTER"));
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public String generateOtp(String username) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpStorage.put(username, otp);
        return otp;
    }

    public boolean verifyOtp(String username, String otp) {
        if (otpStorage.containsKey(username) && otpStorage.get(username).equals(otp)) {
            otpStorage.remove(username);
            return true;
        }
        return false;
    }

    public void updateUser(User user) {
        // Since we are using object references in memory, the user object is already
        // updated.
        // But in a real DB, we would save here.
    }
}
