package com.voting.model;

import java.util.Date;

public class Block {
    private int index;
    private long timestamp;
    private String voteData; // Encrypted
    private String previousHash;
    private String hash;

    public Block(int index, String voteData, String previousHash) {
        this.index = index;
        this.voteData = voteData;
        this.previousHash = previousHash;
        this.timestamp = new Date().getTime();
        this.hash = ""; // Set by service
    }

    public int getIndex() {
        return index;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getVoteData() {
        return voteData;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }
}
