package com.example.badwalletapi.service;

import com.example.badwalletapi.model.*;
import com.example.badwalletapi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WebClient webClient;

    // Créer un portefeuille
    public Wallet createWallet(Wallet wallet) {
        return walletRepository.save(wallet);
    }

    // Lister avec pagination
    public Page<Wallet> listWallets(int page, int size) {
        return walletRepository.findAll(PageRequest.of(page, size));
    }

    // Consulter par téléphone
    public Wallet getByPhone(String phone) {
        return walletRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));
    }

    // Solde
    public Double getBalance(String phone) {
        return getByPhone(phone).getBalance();
    }

    // Dépôt
    public Wallet deposit(Long id, Double amount) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet non trouvé"));
        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.save(wallet);

        Transaction t = new Transaction();
        t.setType("DEPOSIT");
        t.setAmount(amount);
        t.setFees(0.0);
        t.setDescription("Dépôt de " + amount);
        t.setWallet(wallet);
        transactionRepository.save(t);

        return wallet;
    }

    // Retrait avec frais 1% plafonné à 5000
    public Wallet withdraw(String phone, Double amount) {
        Wallet wallet = getByPhone(phone);
        double fees = Math.min(amount * 0.01, 5000);
        double total = amount + fees;

        if (wallet.getBalance() < total)
            throw new RuntimeException("Solde insuffisant");

        wallet.setBalance(wallet.getBalance() - total);
        walletRepository.save(wallet);

        Transaction t = new Transaction();
        t.setType("WITHDRAW");
        t.setAmount(amount);
        t.setFees(fees);
        t.setDescription("Retrait de " + amount + " (frais: " + fees + ")");
        t.setWallet(wallet);
        transactionRepository.save(t);

        return wallet;
    }

    // Transfert
    public void transfer(String senderPhone, String receiverPhone, Double amount) {
        Wallet sender = getByPhone(senderPhone);
        Wallet receiver = getByPhone(receiverPhone);

        if (sender.getBalance() < amount)
            throw new RuntimeException("Solde insuffisant");

        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);
        walletRepository.save(sender);
        walletRepository.save(receiver);

        Transaction t = new Transaction();
        t.setType("TRANSFER");
        t.setAmount(amount);
        t.setFees(0.0);
        t.setDescription("Transfert vers " + receiverPhone);
        t.setWallet(sender);
        transactionRepository.save(t);
    }

    // Historique transactions
    public List<Transaction> getTransactions(String phone) {
        Wallet wallet = getByPhone(phone);
        return transactionRepository.findByWallet(wallet);
    }

    // Payer via payment-service
    public String payFacture(String phone, String serviceName, Double amount) {
        Wallet wallet = getByPhone(phone);
        if (wallet.getBalance() < amount)
            throw new RuntimeException("Solde insuffisant");

        // Appel au payment-service
        List<String> refs = List.of("FAC-" + serviceName + "-3-1");
        webClient.post()
                .uri("/api/factures/pay")
                .bodyValue(refs)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        wallet.setBalance(wallet.getBalance() - amount);
        walletRepository.save(wallet);
        return "Paiement effectué pour " + serviceName;
    }
}