package data;

import model.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Simple JSON helper class for Monas Ticket System.
 * Provides basic JSON serialization without external libraries.
 */
public class JsonHelper {

    // ==================== WRITE METHODS ====================

    public static void writeCards(List<JakCard> cards, String filePath) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        for (int i = 0; i < cards.size(); i++) {
            JakCard c = cards.get(i);
            json.append("  {\n");
            json.append("    \"cardNumber\": \"").append(escapeJson(c.getCardNumber())).append("\",\n");
            json.append("    \"balance\": ").append(c.getBalance()).append("\n");
            json.append("  }");
            if (i < cards.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append("]");
        Files.writeString(Path.of(filePath), json.toString());
    }

    public static void writeTransactions(List<Transaksi> list, String filePath) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("[\n");
        for (int i = 0; i < list.size(); i++) {
            Transaksi t = list.get(i);
            json.append("  {\n");
            json.append("    \"id\": \"").append(escapeJson(t.getId())).append("\",\n");
            json.append("    \"cardNumber\": \"").append(escapeJson(t.getCardNumber())).append("\",\n");
            json.append("    \"tiketJenis\": \"").append(escapeJson(t.getTiketJenis())).append("\",\n");
            json.append("    \"kategori\": \"").append(escapeJson(t.getKategoriPengunjung())).append("\",\n");
            json.append("    \"amount\": ").append(t.getAmount()).append(",\n");
            json.append("    \"jumlah\": ").append(t.getJumlah()).append(",\n");
            json.append("    \"timestamp\": ").append(t.getTimestamp()).append(",\n");
            json.append("    \"namaPembeli\": \"").append(escapeJson(t.getNamaPembeli())).append("\",\n");
            json.append("    \"tanggalBeli\": ").append(t.getTanggalBeli()).append("\n");
            json.append("  }");
            if (i < list.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append("]");
        Files.writeString(Path.of(filePath), json.toString());
    }

    // ==================== READ METHODS ====================

    public static List<JakCard> readCards(String filePath) throws IOException {
        List<JakCard> list = new ArrayList<>();
        String content = Files.readString(Path.of(filePath));
        List<Map<String, String>> items = parseJsonArray(content);
        for (Map<String, String> item : items) {
            String num = item.get("cardNumber");
            double bal = Double.parseDouble(item.getOrDefault("balance", "0"));
            list.add(new JakCard(num, bal));
        }
        return list;
    }

    public static List<Transaksi> readTransactions(String filePath) throws IOException {
        List<Transaksi> list = new ArrayList<>();
        String content = Files.readString(Path.of(filePath));
        List<Map<String, String>> items = parseJsonArray(content);
        for (Map<String, String> item : items) {
            String id = item.get("id");
            String card = item.get("cardNumber");
            String jenis = item.get("tiketJenis");
            String kategori = item.get("kategori");
            double amount = Double.parseDouble(item.getOrDefault("amount", "0"));
            String namaPembeli = item.getOrDefault("namaPembeli", "Umum");
            int jumlah = 1;
            if (item.containsKey("jumlah")) {
                try { jumlah = Integer.parseInt(item.get("jumlah")); } catch (NumberFormatException ex) { jumlah = 1; }
            }
            Transaksi t = new Transaksi(card, jenis, kategori, amount, namaPembeli, jumlah);
            // Restore persisted id and tanggalBeli if present
            if (id != null && !id.isEmpty()) {
                t.setId(id);
            }
            if (item.containsKey("tanggalBeli")) {
                try {
                    long tb = Long.parseLong(item.get("tanggalBeli"));
                    t.setTanggalBeli(tb);
                } catch (NumberFormatException ex) {
                    // ignore
                }
            }
            list.add(t);
        }
        return list;
    }

    // ==================== HELPER METHODS ====================

    private static String escapeJson(String s) {
        if (s == null)
            return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static List<Map<String, String>> parseJsonArray(String json) {
        List<Map<String, String>> result = new ArrayList<>();
        json = json.trim();
        if (!json.startsWith("["))
            return result;

        int depth = 0;
        int start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') {
                if (depth == 1)
                    start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 1 && start >= 0) {
                    String obj = json.substring(start, i + 1);
                    result.add(parseJsonObject(obj));
                    start = -1;
                }
            } else if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
            }
        }
        return result;
    }

    private static Map<String, String> parseJsonObject(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim();
        if (!json.startsWith("{"))
            return map;

        // Remove outer braces
        json = json.substring(1, json.lastIndexOf('}'));

        // Simple key-value parsing
        String[] lines = json.split(",\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty())
                continue;

            int colonPos = line.indexOf(':');
            if (colonPos > 0) {
                String key = line.substring(0, colonPos).trim().replace("\"", "");
                String value = line.substring(colonPos + 1).trim();
                // Remove trailing comma
                if (value.endsWith(","))
                    value = value.substring(0, value.length() - 1);
                // Remove quotes if present
                if (value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }
                map.put(key, value);
            }
        }
        return map;
    }
}
