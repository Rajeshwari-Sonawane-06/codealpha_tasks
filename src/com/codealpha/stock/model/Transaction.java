package com.codealpha.stock.model;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record Transaction(String type, String symbol, int qty, double price, LocalTime time) {
    @Override
    public String toString() {
        return String.format("[%s] %s %d unit(s) of %s @ ₹%.2f",
                time.format(DateTimeFormatter.ofPattern("HH:mm:ss")), type, qty, symbol, price);
    }
}