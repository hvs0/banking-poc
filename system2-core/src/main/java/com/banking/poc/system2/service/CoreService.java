package com.banking.poc.system2.service;

import com.banking.poc.system2.dto.ProcessRequest;
import com.banking.poc.system2.dto.ProcessResponse;
import com.banking.poc.system2.model.Card;
import com.banking.poc.system2.model.Transaction;
import com.banking.poc.system2.repository.CardRepository;
import com.banking.poc.system2.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.Optional;

@Service
public class CoreService {

    @Autowired
    private CardRepository cardRepo;

    @Autowired
    private TransactionRepository txRepo;

    /**
     * Process a banking transaction for a given user.
     */
    public ProcessResponse process(String username, ProcessRequest req) {
        Optional<Card> opt = cardRepo.findByCardNumber(req.card_number);
        ProcessResponse resp = new ProcessResponse();

        if (opt.isEmpty()) {
            resp.status = "DECLINED";
            resp.reason = "Invalid card";
            resp.message = "Card not found";
            logTx(username, req, resp);
            return resp;
        }

        Card card = opt.get();

        // PIN check
        if (!verifyPin(req.pin, card.getPinHash())) {
            resp.status = "DECLINED";
            resp.reason = "Invalid PIN";
            resp.message = "Authentication failed";
            logTx(username, req, resp);
            return resp;
        }

        // Top-up
        if ("topup".equalsIgnoreCase(req.type)) {
            card.setBalance(card.getBalance() + req.amount);
            cardRepo.save(card);

            resp.status = "APPROVED";
            resp.message = "Top-up successful";
            resp.newBalance = card.getBalance();
            logTx(username, req, resp);
            return resp;
        }

        // Withdrawal
        if ("withdraw".equalsIgnoreCase(req.type)) {
            if (card.getBalance() < req.amount) {
                resp.status = "DECLINED";
                resp.reason = "Insufficient funds";
                resp.message = "Withdrawal declined";
                resp.newBalance = card.getBalance();
                logTx(username, req, resp);
                return resp;
            }

            card.setBalance(card.getBalance() - req.amount);
            cardRepo.save(card);

            resp.status = "APPROVED";
            resp.message = "Withdrawal successful";
            resp.newBalance = card.getBalance();
            logTx(username, req, resp);
            return resp;
        }

        // Unknown type
        resp.status = "DECLINED";
        resp.reason = "Invalid type";
        resp.message = "Transaction type not supported";
        logTx(username, req, resp);
        return resp;
    }

    /**
     * Save a transaction log entry.
     */
    private void logTx(String username, ProcessRequest req, ProcessResponse resp) {
        Transaction tx = new Transaction();
        tx.setUsername(username);
        tx.setCardNumber(req.card_number);
        tx.setType(req.type);
        tx.setAmount(req.amount);
        tx.setStatus(resp.status);
        txRepo.save(tx);
    }

    /**
     * Verify a raw PIN against a stored SHA-256 hash.
     */
    private boolean verifyPin(String raw, String storedHash) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(raw.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) sb.append(String.format("%02x", b));
            return sb.toString().equals(storedHash);
        } catch (Exception e) {
            return false;
        }
    }
}
