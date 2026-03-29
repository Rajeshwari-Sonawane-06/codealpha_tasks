package com.codealpha.stock.model;
import java.util.*;

public class Portfolio {
    private double balance;
    private final Map<String, Integer> holdings = new HashMap<>();
    private final List<Transaction> history = new ArrayList<>(); // java.util.List

    public Portfolio(double initial) { this.balance = initial; }
    public synchronized void updateBalance(double amt) { this.balance += amt; }
    public synchronized double getBalance() { return balance; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public List<Transaction> getHistory() { return history; }

    public synchronized void modifyHolding(String s, int q) {
        holdings.put(s, holdings.getOrDefault(s, 0) + q);
    }

    public double getNetWorth(List<Stock> market) {
        double worth = balance;
        for (Stock s : market) {
            worth += holdings.getOrDefault(s.getSymbol(), 0) * s.getPrice();
        }
        return worth;
    }
}