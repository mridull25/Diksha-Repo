package com.voting.service;

import com.voting.model.Block;
import java.util.ArrayList;
import java.util.List;

public class BlockchainService {

    private List<Block> chain;
    private EncryptionService encryptionService;

    public BlockchainService(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
        this.chain = new ArrayList<>();
        createGenesisBlock();
    }

    private void createGenesisBlock() {
        Block genesis = new Block(0, "Genesis Block", "0");
        genesis.setHash(calculateHash(genesis));
        chain.add(genesis);
    }

    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    public void addBlock(String voteData) {
        Block previousBlock = getLatestBlock();
        Block newBlock = new Block(previousBlock.getIndex() + 1, voteData, previousBlock.getHash());
        newBlock.setHash(calculateHash(newBlock));
        chain.add(newBlock);
    }

    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block currentBlock = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            if (!currentBlock.getHash().equals(calculateHash(currentBlock))) {
                System.out.println("Block " + i + " hash invalid.");
                return false;
            }

            if (!currentBlock.getPreviousHash().equals(previousBlock.getHash())) {
                System.out.println("Block " + i + " previous hash invalid.");
                return false;
            }
        }
        return true;
    }

    private String calculateHash(Block block) {
        String dataToHash = block.getIndex() + block.getPreviousHash() + block.getTimestamp() + block.getVoteData();
        return encryptionService.calculateHash(dataToHash);
    }

    public List<Block> getChain() {
        return chain;
    }
}
