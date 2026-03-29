package com.codealpha.stock.service;
import com.codealpha.stock.core.MarketConstants;
import com.codealpha.stock.model.Portfolio;
import java.io.*;

public class PersistenceService {
    public static void save(Portfolio p) {
        new File("data").mkdirs();
        try (PrintWriter out = new PrintWriter(new FileWriter(MarketConstants.SAVE_FILE))) {
            out.println(p.getBalance());
            p.getHoldings().forEach((k, v) -> out.println(k + ":" + v));
        } catch (IOException e) { e.printStackTrace(); }
    }
    public static void load(Portfolio p) {
        File f = new File(MarketConstants.SAVE_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            p.updateBalance(Double.parseDouble(br.readLine()) - p.getBalance());
            String line;
            while ((line = br.readLine()) != null) {
                String[] pts = line.split(":");
                p.modifyHolding(pts[0], Integer.parseInt(pts[1]));
            }
        } catch (Exception e) { System.out.println("Starting fresh session."); }
    }
}