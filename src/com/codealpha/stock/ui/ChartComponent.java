package com.codealpha.stock.ui;
import com.codealpha.stock.core.MarketConstants;
import com.codealpha.stock.model.Stock;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.List;

public class ChartComponent extends JPanel {
    private Stock stock;
    public void setStock(Stock s) { this.stock = s; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (stock == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(MarketConstants.TERMINAL_BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        List<Double> h = stock.getHistory();
        double max = h.stream().max(Double::compare).orElse(1.0);
        double min = h.stream().min(Double::compare).orElse(0.0);
        double range = Math.max(1, max - min);

        g2.setColor(new Color(255, 255, 255, 30));
        int midY = getHeight() - (int)((stock.getOpen() - min) / range * (getHeight() - 80)) - 40;
        g2.drawLine(0, midY, getWidth(), midY);

        Path2D.Double path = new Path2D.Double();
        double xStep = (double) getWidth() / (h.size() - 1);
        for (int i = 0; i < h.size(); i++) {
            double x = i * xStep;
            double y = getHeight() - ((h.get(i) - min) / range * (getHeight() - 80)) - 40;
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        g2.setStroke(new BasicStroke(2.5f));
        g2.setColor(stock.getChange() >= 0 ? MarketConstants.CHART_GREEN : MarketConstants.CHART_RED);
        g2.draw(path);
    }
}