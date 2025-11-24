package com.voting;

import com.voting.model.Candidate;
import com.voting.model.User;
import com.voting.model.Block;
import com.voting.service.AuthService;
import com.voting.service.BlockchainService;
import com.voting.service.EncryptionService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static AuthService authService;
    private static BlockchainService blockchainService;
    private static EncryptionService encryptionService;
    private static List<Candidate> candidates;
    private static boolean electionOpen = true;
    private static Scanner scanner;

    public static void main(String[] args) {
        encryptionService = new EncryptionService();
        blockchainService = new BlockchainService(encryptionService);
        authService = new AuthService();
        candidates = new ArrayList<>();
        scanner = new Scanner(System.in);

        // Seed Candidates
        candidates.add(new Candidate("1", "Alice", "Party A"));
        candidates.add(new Candidate("2", "Bob", "Party B"));

        System.out.println("=========================================");
        System.out.println("   SECURE ONLINE VOTING SYSTEM (CLI)   ");
        System.out.println("=========================================");

        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                handleLogin();
            } else if (choice.equals("2")) {
                System.out.println("Exiting...");
                break;
            } else {
                System.out.println("Invalid option.");
            }
        }
    }

    private static void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);
        if (user != null) {
            // OTP Step
            String otp = authService.generateOtp(username);
            System.out.println("\n[SYSTEM] OTP sent to device: " + otp); // Simulating SMS
            System.out.print("Enter OTP: ");
            String inputOtp = scanner.nextLine();

            if (authService.verifyOtp(username, inputOtp)) {
                System.out.println("Login Successful!");
                if (user.getRole().equals("ADMIN")) {
                    adminMenu(user);
                } else {
                    voterMenu(user);
                }
            } else {
                System.out.println("Invalid OTP.");
            }
        } else {
            System.out.println("Invalid Credentials.");
        }
    }

    private static void voterMenu(User user) {
        while (true) {
            System.out.println("\n--- VOTER DASHBOARD (" + user.getUsername() + ") ---");
            System.out.println("1. Cast Vote");
            System.out.println("2. View Status");
            System.out.println("3. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                if (user.hasVoted()) {
                    System.out.println("You have already voted!");
                } else if (!electionOpen) {
                    System.out.println("Election is CLOSED.");
                } else {
                    castVote(user);
                }
            } else if (choice.equals("2")) {
                System.out.println("Has Voted: " + user.hasVoted());
                System.out.println("Election Status: " + (electionOpen ? "OPEN" : "CLOSED"));
            } else if (choice.equals("3")) {
                break;
            }
        }
    }

    private static void castVote(User user) {
        System.out.println("\nCandidates:");
        for (Candidate c : candidates) {
            System.out.println(c);
        }
        System.out.print("Enter Candidate ID: ");
        String candidateId = scanner.nextLine();

        boolean valid = false;
        for (Candidate c : candidates) {
            if (c.getId().equals(candidateId)) {
                valid = true;
                break;
            }
        }

        if (valid) {
            // Encrypt Vote
            // Format: "candidateId:voterHash"
            String voterHash = encryptionService.calculateHash(user.getUsername());
            String rawVote = candidateId + ":" + voterHash;
            String encryptedVote = encryptionService.encrypt(rawVote);

            blockchainService.addBlock(encryptedVote);
            user.setHasVoted(true);
            authService.updateUser(user);
            System.out.println("Vote Cast Successfully! Added to Blockchain.");
        } else {
            System.out.println("Invalid Candidate ID.");
        }
    }

    private static void adminMenu(User user) {
        while (true) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. Toggle Election Status (Current: " + (electionOpen ? "OPEN" : "CLOSED") + ")");
            System.out.println("2. Add Candidate");
            System.out.println("3. View Results");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                electionOpen = !electionOpen;
                System.out.println("Election is now " + (electionOpen ? "OPEN" : "CLOSED"));
            } else if (choice.equals("2")) {
                System.out.print("Name: ");
                String name = scanner.nextLine();
                System.out.print("Party: ");
                String party = scanner.nextLine();
                String id = String.valueOf(candidates.size() + 1);
                candidates.add(new Candidate(id, name, party));
                System.out.println("Candidate Added.");
            } else if (choice.equals("3")) {
                if (electionOpen) {
                    System.out.println("Cannot view results while election is OPEN.");
                } else {
                    showResults();
                }
            } else if (choice.equals("4")) {
                break;
            }
        }
    }

    private static void showResults() {
        if (!blockchainService.isChainValid()) {
            System.out.println("CRITICAL: Blockchain integrity compromised!");
            return;
        }

        Map<String, Integer> tally = new HashMap<>();
        for (Candidate c : candidates) {
            tally.put(c.getId(), 0);
        }

        List<Block> chain = blockchainService.getChain();
        // Skip Genesis
        for (int i = 1; i < chain.size(); i++) {
            String encrypted = chain.get(i).getVoteData();
            String decrypted = encryptionService.decrypt(encrypted);
            if (decrypted != null) {
                String[] parts = decrypted.split(":");
                String candidateId = parts[0];
                tally.put(candidateId, tally.getOrDefault(candidateId, 0) + 1);
            }
        }

        System.out.println("\n--- ELECTION RESULTS ---");
        for (Candidate c : candidates) {
            System.out.println(c.getName() + " (" + c.getParty() + "): " + tally.get(c.getId()) + " votes");
        }
    }
}
