package com.codealpha.stock.model;
import com.codealpha.stock.core.Sector;
import java.util.*;

public class Stock {
    private final String symbol;
    private final Sector sector;
    private double price, open;
    private final double volatility;
    private final LinkedList<Double> history = new LinkedList<>();

    public Stock(String symbol, Sector sector, double price, double vol) {
        this.symbol = symbol; this.sector = sector;
        this.price = this.open = price; this.volatility = vol;
        for(int i=0; i<60; i++) history.add(price);
    }

    public synchronized void tick(double bias) {
        double change = price * (volatility * new Random().nextGaussian() + bias);
        this.price = Math.max(1.0, price + change);
        history.add(price);
        if (history.size() > 60) history.removeFirst();
    }

    public String getSymbol() { return symbol; }
    public Sector getSector() { return sector; }
    public synchronized double getPrice() { return price; }
    public synchronized double getOpen() { return open; }
    public synchronized double getChange() { return ((price - open) / open) * 100; }
    public synchronized List<Double> getHistory() { return new ArrayList<>(history); }
}