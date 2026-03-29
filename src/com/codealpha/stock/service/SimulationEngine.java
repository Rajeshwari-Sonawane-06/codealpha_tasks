package com.codealpha.stock.service;
import com.codealpha.stock.core.MarketConstants;
import java.util.concurrent.*;
import javax.swing.SwingUtilities;

public class SimulationEngine {
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final TradingService ts;
    private final Runnable cb;

    public SimulationEngine(TradingService ts, Runnable cb) { this.ts = ts; this.cb = cb; }

    public void start() {
        executor.scheduleAtFixedRate(() -> {
            ts.updateMarket();
            SwingUtilities.invokeLater(cb);
        }, 0, MarketConstants.TICK_SPEED_MS, TimeUnit.MILLISECONDS);
    }
}