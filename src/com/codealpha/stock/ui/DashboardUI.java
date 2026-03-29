package com.codealpha.stock.ui;

import com.codealpha.stock.model.*;
import com.codealpha.stock.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List; // THIS IS THE FIX FOR YOUR ERROR

public class DashboardUI extends JFrame {
    private final TradingService ts = new TradingService();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Symbol", "Price", "Change %"}, 0);
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JLabel statsLabel = new JLabel();
    private final JLabel newsLabel = new JLabel();
    private final ChartComponent chart = new ChartComponent();
    private final JTable table = new JTable(model);

    public DashboardUI() {
        setTitle("Elite Trader Terminal v3.0");
        setSize(1300, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(350, 800));
        table.setRowHeight(35);
        left.add(new JScrollPane(table), BorderLayout.CENTER);

        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setPreferredSize(new Dimension(1300, 180));
        historyScroll.setBorder(BorderFactory.createTitledBorder("Live Order Book"));

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(30, 30, 45));
        side.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        statsLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        statsLabel.setForeground(Color.CYAN);
        newsLabel.setForeground(Color.YELLOW);

        JButton buyBtn = new JButton("BUY 1 UNIT");
        JButton sellBtn = new JButton("SELL 1 UNIT");

        buyBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r != -1) ts.executeTrade(ts.getMarket().get(r), 1, true);
        });
        sellBtn.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r != -1) ts.executeTrade(ts.getMarket().get(r), 1, false);
        });

        side.add(statsLabel); side.add(Box.createRigidArea(new Dimension(0, 10)));
        side.add(newsLabel); side.add(Box.createRigidArea(new Dimension(0, 40)));
        side.add(buyBtn); side.add(Box.createRigidArea(new Dimension(0, 10)));
        side.add(sellBtn);

        add(left, BorderLayout.WEST);
        add(chart, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        add(historyScroll, BorderLayout.SOUTH);

        new SimulationEngine(ts, this::refresh).start();
    }

    private void refresh() {
        int sel = table.getSelectedRow();
        model.setRowCount(0);
        for (Stock s : ts.getMarket()) {
            model.addRow(new Object[]{s.getSymbol(), String.format("%.2f", s.getPrice()), String.format("%.2f%%", s.getChange())});
        }
        if (sel != -1) {
            table.setRowSelectionInterval(sel, sel);
            chart.setStock(ts.getMarket().get(sel));
        }

        statsLabel.setText("NET WORTH: ₹" + String.format("%.2f", ts.getPortfolio().getNetWorth(ts.getMarket())));
        newsLabel.setText("NEWS: " + ts.getHeadline());

        historyModel.clear();
        List<Transaction> txs = ts.getPortfolio().getHistory();
        for (int i = txs.size() - 1; i >= 0; i--) {
            historyModel.addElement(txs.get(i).toString());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardUI().setVisible(true));
    }
}
