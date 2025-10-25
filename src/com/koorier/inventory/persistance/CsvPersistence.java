package com.koorier.inventory.persistance;

import com.koorier.inventory.model.Product;

import java.io.*;
import java.util.*;

public class CsvPersistence {
    // CSV format: id,name,quantity,threshold
    public static void save(String path, Map<String, Product> products) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(path))) {
            for (Product p : products.values()) {
                out.printf("%s,%s,%d,%d%n",
                        escape(p.getId()), escape(p.getName()), p.getQuantity(), p.getReorderThreshold());
            }
        }
    }

    public static Map<String, Product> load(String path) throws IOException {
        Map<String, Product> map = new HashMap<>();
        File f = new File(path);
        if (!f.exists()) return map;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = splitCsv(line);
                if (parts.length < 4) continue;
                String id = unescape(parts[0]);
                String name = unescape(parts[1]);
                int qty = Integer.parseInt(parts[2]);
                int thr = Integer.parseInt(parts[3]);
                map.put(id, new Product(id, name, qty, thr));
            }
        }
        return map;
    }

    private static String escape(String s) { return s.replace("\\", "\\\\").replace(",", "\\,"); }
    private static String unescape(String s) { return s.replace("\\,", ",").replace("\\\\", "\\"); }

    private static String[] splitCsv(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (esc) { cur.append(c); esc = false; continue; }
            if (c == '\\') { esc = true; continue; }
            if (c == ',') { parts.add(cur.toString()); cur.setLength(0); continue; }
            cur.append(c);
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}
