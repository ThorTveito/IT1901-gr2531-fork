package core;

import java.io.*;
import java.util.*;

public class FileHandler {
    private static final String FILE_NAME = "Active_pools.json";

    // Save pool to file
    public static void savePool(Pool pool) throws IOException {
        List<Pool> pools = loadPools();
        pools.add(pool);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            writer.write("[\n");
            for (int i = 0; i < pools.size(); i++) {
                Pool p = pools.get(i);
                writer.write(toJson(p));
                if (i < pools.size() - 1) writer.write(",\n");
            }
            writer.write("\n]");
        }
    }

    // Load pools from file
    public static List<Pool> loadPools() throws IOException {
        File file = new File(FILE_NAME);
        if (!file.exists()) return new ArrayList<>();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        String content = sb.toString().trim();
        if (content.isEmpty() || content.equals("[]")) {
            return new ArrayList<>();
        }

        return parsePoolsFromJson(content);
    }

    private static List<Pool> parsePoolsFromJson(String jsonContent) {
        List<Pool> pools = new ArrayList<>();
        
        // Remove outer brackets and split by },{ pattern
        String content = jsonContent.substring(1, jsonContent.length() - 1).trim();
        
        // Find complete pool objects by counting braces
        List<String> poolObjects = new ArrayList<>();
        int braceCount = 0;
        int start = 0;
        
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') {
                if (braceCount == 0) start = i;
                braceCount++;
            } else if (c == '}') {
                braceCount--;
                if (braceCount == 0) {
                    poolObjects.add(content.substring(start, i + 1));
                }
            }
        }
        
        // Parse each pool object
        for (String poolJson : poolObjects) {
            Pool pool = parsePool(poolJson);
            if (pool != null) {
                pools.add(pool);
            }
        }
        
        return pools;
    }

    private static Pool parsePool(String json) {
        try {
            // Extract basic info
            String id = extractString(json, "id");
            String name = extractString(json, "name");
            
            // Parse users array
            List<User> users = new ArrayList<>();
            String usersSection = extractArray(json, "users");
            if (!usersSection.isEmpty()) {
                String[] userObjects = splitObjects(usersSection);
                for (String userJson : userObjects) {
                    String userId = extractString(userJson, "id");
                    String userName = extractString(userJson, "name");
                    if (!userId.isEmpty() && !userName.isEmpty()) {
                        users.add(new User(userId, userName));
                    }
                }
            }
            
            // Create pool
            Pool pool = new Pool(id, name, users);
            
            // Parse expenses array
            String expensesSection = extractArray(json, "expenses");
            if (!expensesSection.isEmpty()) {
                String[] expenseObjects = splitObjects(expensesSection);
                for (String expenseJson : expenseObjects) {
                    String expenseId = extractString(expenseJson, "id");
                    String expenseName = extractString(expenseJson, "name");
                    String amountStr = extractValue(expenseJson, "amount");
                    String paidByName = extractString(expenseJson, "paidBy");
                    
                    if (!expenseId.isEmpty() && !expenseName.isEmpty() && !amountStr.isEmpty() && !paidByName.isEmpty()) {
                        double amount = Double.parseDouble(amountStr);
                        
                        // Find the user who paid
                        User paidBy = users.stream()
                            .filter(u -> u.getName().equals(paidByName))
                            .findFirst()
                            .orElse(null);
                        
                        if (paidBy != null) {
                            Expense expense = new Expense(expenseId, expenseName, amount, paidBy, new ArrayList<>(users));
                            pool.addExpense(expense);
                        }
                    }
                }
            }
            
            return pool;
        } catch (Exception e) {
            System.err.println("Error parsing pool: " + e.getMessage());
            return null;
        }
    }

    private static String extractArray(String json, String arrayName) {
        String pattern = "\"" + arrayName + "\":[";
        int start = json.indexOf(pattern);
        if (start == -1) return "";
        
        start = json.indexOf("[", start) + 1;
        int bracketCount = 1;
        int pos = start;
        
        while (bracketCount > 0 && pos < json.length()) {
            char c = json.charAt(pos);
            if (c == '[') bracketCount++;
            else if (c == ']') bracketCount--;
            pos++;
        }
        
        return json.substring(start, pos - 1);
    }

    private static String[] splitObjects(String arrayContent) {
        if (arrayContent.trim().isEmpty()) return new String[0];
        
        List<String> objects = new ArrayList<>();
        int braceCount = 0;
        int start = -1;
        
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '{') {
                if (braceCount == 0) start = i;
                braceCount++;
            } else if (c == '}') {
                braceCount--;
                if (braceCount == 0 && start != -1) {
                    objects.add(arrayContent.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        
        return objects.toArray(new String[0]);
    }

    private static String extractString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) return "";
        
        start += pattern.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "";
        
        return json.substring(start, end);
    }

    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":";
        int start = json.indexOf(pattern);
        if (start == -1) return "";
        
        start += pattern.length();
        
        // Skip whitespace
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        
        // Find end of value (comma, brace, or end)
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']') break;
            end++;
        }
        
        return json.substring(start, end).trim();
    }

    // Your existing toJson method (keep this the same)
    private static String toJson(Pool pool) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":\"").append(pool.getId()).append("\",");
        sb.append("\"name\":\"").append(pool.getName()).append("\",");

        // Users
        sb.append("\"users\":[");
        for (int i = 0; i < pool.getUsers().size(); i++) {
            User u = pool.getUsers().get(i);
            sb.append("{\"id\":\"").append(u.getId()).append("\",");
            sb.append("\"name\":\"").append(u.getName()).append("\"}");
            if (i < pool.getUsers().size() - 1) sb.append(",");
        }
        sb.append("],");

        // Expenses
        sb.append("\"expenses\":[");
        for (int i = 0; i < pool.getExpenses().size(); i++) {
            Expense e = pool.getExpenses().get(i);
            sb.append("{\"id\":\"").append(e.getId()).append("\",");
            sb.append("\"name\":\"").append(e.getName()).append("\",");
            sb.append("\"amount\":").append(e.getAmount()).append(",");
            sb.append("\"paidBy\":\"").append(e.getPaidBy().getName()).append("\"}");
            if (i < pool.getExpenses().size() - 1) sb.append(",");
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }
}