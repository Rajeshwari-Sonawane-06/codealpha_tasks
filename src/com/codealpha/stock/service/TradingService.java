package com.codealpha.stock.service;
import com.codealpha.stock.core.*;
import com.codealpha.stock.model.*;
import java.time.LocalTime;
import java.util.*;

public class TradingService {
    private final List<Stock> market = new ArrayList<>();
    private final Portfolio portfolio = new Portfolio(MarketConstants.STARTING_CASH);
    private NewsEvent activeNews = null;

    public TradingService() {
        market.add(new Stock("NVDA", Sector.TECH, 900.0, 0.04));
        market.add(new Stock("BTC", Sector.CRYPTO, 65000.0, 0.12));
        market.add(new Stock("TSLA", Sector.AUTO, 170.0, 0.07));
        PersistenceService.load(portfolio);
    }

    public void updateMarket() {
        if (new Random().nextDouble() < 0.04) activeNews = new NewsEvent("Bull Run!", Sector.TECH, 0.02);
        else if (new Random().nextDouble() < 0.02) activeNews = new NewsEvent("Market Drop", null, -0.04);

        double bias = (activeNews != null) ? activeNews.impact() : 0.001;
        for (Stock s : market) {
            double sBias = (activeNews != null && s.getSector() == activeNews.targetSector()) ? activeNews.impact() : 0;
            s.tick(bias + sBias);
        }
    }

    public synchronized boolean executeTrade(Stock s, int qty, boolean buy) {
        double cost = s.getPrice() * qty;
        if (buy) {
            if (portfolio.getBalance() < cost) return false;
            portfolio.updateBalance(-cost);
            portfolio.modifyHolding(s.getSymbol(), qty);
            portfolio.getHistory().add(new Transaction("BUY", s.getSymbol(), qty, s.getPrice(), LocalTime.now()));
        } else {
            if (portfolio.getHoldings().getOrDefault(s.getSymbol(), 0) < qty) return false;
            portfolio.updateBalance(cost);
            portfolio.modifyHolding(s.getSymbol(), -qty);
            portfolio.getHistory().add(new Transaction("SELL", s.getSymbol(), qty, s.getPrice(), LocalTime.now()));
        }
        PersistenceService.save(portfolio);
        return true;
    }

    public List<Stock> getMarket() { return market; }
    public Portfolio getPortfolio() { return portfolio; }
    public String getHeadline() { return activeNews != null ? activeNews.headline() : "Market Stable"; }
}