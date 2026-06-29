package com.example.badwalletapi.controller;

import com.example.badwalletapi.model.*;
import com.example.badwalletapi.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    public Wallet create(@RequestBody Wallet wallet) {
        return walletService.createWallet(wallet);
    }

    @GetMapping
    public Page<Wallet> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return walletService.listWallets(page, size);
    }

    @GetMapping("/{phone}")
    public Wallet getByPhone(@PathVariable String phone) {
        return walletService.getByPhone(phone);
    }

    @GetMapping("/{phone}/balance")
    public Double getBalance(@PathVariable String phone) {
        return walletService.getBalance(phone);
    }

    @PostMapping("/{id}/deposit")
    public Wallet deposit(@PathVariable Long id,
                          @RequestBody Map<String, Object> body) {
        Double amount = Double.valueOf(body.get("amount").toString());
        return walletService.deposit(id, amount);
    }

    @PostMapping("/withdraw")
    public Wallet withdraw(@RequestBody Map<String, Object> body) {
        return walletService.withdraw(
                body.get("phoneNumber").toString(),
                Double.valueOf(body.get("amount").toString()));
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody Map<String, Object> body) {
        walletService.transfer(
                body.get("senderPhone").toString(),
                body.get("receiverPhone").toString(),
                Double.valueOf(body.get("amount").toString()));
        return "Transfert effectué";
    }

    @PostMapping("/pay")
    public String pay(@RequestBody Map<String, Object> body) {
        return walletService.payFacture(
                body.get("phoneNumber").toString(),
                body.get("serviceName").toString(),
                Double.valueOf(body.get("amount").toString()));
    }

    @GetMapping("/{phone}/transactions")
    public List<Transaction> getTransactions(@PathVariable String phone) {
        return walletService.getTransactions(phone);
    }
}