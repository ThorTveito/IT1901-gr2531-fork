package core;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles file operations for reading and writing pool data to/from JSON files.
 * Manages persistence of pool information in the file system.
 */
public class FileHandler {
    private static final Path FILE_PATH = Path.of("data", "Active_pools.json");

    /**
     * Saves a new pool to the list of pools in the JSON file.
     * Creates the data directory if it doesn't exist.
     * 
     * @param pool the pool to save
     * @throws IOException if an I/O error occurs during file operations
     * @throws IllegalArgumentException if pool is null
     */
    public static void savePool(Pool pool) throws IOException {
        if (pool == null) {
            throw new IllegalArgumentException("Pool cannot be null");
        }
        
        // Ensure the directory exists
        Files.createDirectories(FILE_PATH.getParent());
        
        List<Pool> pools = loadPools(); // First we want to load existing pools. Function below
        pools.add(pool);
        // Then we write back every pool in the pools list using buffered writer
        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE_PATH,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("[\n");
            for (int i = 0; i < pools.size(); i++) {
                Pool p = pools.get(i);
                writer.write(toJson(p)); // toJson converts a pool object to a JSON string. Function below
                if (i < pools.size() - 1) writer.write(",\n");
            }
            writer.write("\n]"); // Closed bracket to finish of the array of pools in the JSON file
        }
    }

    /**
     * Loads all pools from the JSON file and returns them as a list.
     * If the file doesn't exist, returns an empty list.
     * 
     * @return a list of all pools stored in the file
     * @throws IOException if an I/O error occurs during file operations
     */
    public static List<Pool> loadPools() throws IOException {
        if (!Files.exists(FILE_PATH)) {
            return new ArrayList<>();
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(FILE_PATH, StandardCharsets.UTF_8)) {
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
    // This is where our string from sb above goes to become a true list of pools
    private static List<Pool> parsePoolsFromJson(String jsonContent) {
        List<Pool> pools = new ArrayList<>();
        
        // Remove outer brackets of the jsonContent
        String content = jsonContent.substring(1, jsonContent.length() - 1).trim();
        
        // We will now count "{" and "}" to find every pool object and add them to the list "poolObjects"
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
        
        // Now that we have every pool object as a string in poolObjects, we parse each one
        for (String poolJson : poolObjects) {
            Pool pool = parsePool(poolJson); // the parsing happens with the next function.
            if (pool != null) {
                pools.add(pool); // we then add the pool to the list of pools, and viola! The load is complete
            }
        }
        
        return pools;
    }

    // The rest here are helper functions and helper functions of helper functions.
    // First we have parsePool, which takes the string above (should be the string of a single pool object) and makes it into a pool object
    private static Pool parsePool(String json) {
        try {
            // Extract id and name
            String id = extractString(json, "id"); // helper function to extract a string value based on the "key" name (below)
            String name = extractString(json, "name"); 
            
            // We go through the part of the string that should be the users array
            List<User> users = new ArrayList<>();
            String usersSection = extractArray(json, "users"); // helper function to extract the array part (below)
            if (!usersSection.isEmpty()) {
                String[] userObjects = splitObjects(usersSection); // using another helper function to split the string into "user-object" strings (below)
                for (String userJson : userObjects) { // from there we extract the name and id in each string to make a user object
                    String userId = extractString(userJson, "id");
                    String userName = extractString(userJson, "name");
                    if (!userId.isEmpty() && !userName.isEmpty()) {
                        users.add(new User(userId, userName));
                    }
                }
            }
        
            // We can now init a new pool, and all that remains is adding the expenses.
            Pool pool = new Pool(id, name, users);
            
            // Time to get the expenses out of the string. First we use the same helper function as for users to get the array part of the string
            String expensesSection = extractArray(json, "expenses");
            if (!expensesSection.isEmpty()) {
                String[] expenseObjects = splitObjects(expensesSection); // and again we split it into "expense-object" strings
                for (String expenseJson : expenseObjects) { // and extract the relevant info from each of the "expense-object" strings to make a real expense object
                    String expenseId = extractString(expenseJson, "id");
                    String expenseName = extractString(expenseJson, "name");
                    String amountStr = extractValue(expenseJson, "amount");
                    String paidByName = extractString(expenseJson, "paidBy");
                    // Next we check that every field is *good enough*
                    if (!expenseId.isEmpty() && !expenseName.isEmpty() && !amountStr.isEmpty() && !paidByName.isEmpty()) {
                        double amount = Double.parseDouble(amountStr);
                        
                        // We double check that the user who paid is actually a user in the pool
                        User paidBy = users.stream()
                            .filter(u -> u.getName().equals(paidByName))
                            .findFirst()
                            .orElse(null); // if the user is MIA, paidBy is null
    
                        if (paidBy != null) { // if everything checks out, we are good to go
                            Expense expense = new Expense(expenseId, expenseName, amount, paidBy, new ArrayList<>(users));
                            pool.addExpense(expense);
                        }
                    }
                }
            } // With expenses also added, we can return the pool object to the the parsePools function above, to be added to the list of pools
            return pool;
        } catch (Exception e) {
            System.err.println("Error parsing pool: " + e.getMessage());
            return null;
        }
    }
    // helper function to extract array part of a string based on the "key" name (either users or expenses)
    private static String extractArray(String json, String arrayName) {
        String pattern = "\"" + arrayName + "\":["; // we look for this substring and find its index in the string
        int start = json.indexOf(pattern);
        if (start == -1) return ""; // in case we dont find it
        
        int arrayStart = json.indexOf("[", start); // from the point where "pattern" was found (either the start of user or expenses array) we look for the start of the array
        int arrayEnd = json.indexOf("]", arrayStart) + 1; // we then find the next "]" from the point of the last "[" (the end of this array)
    
        return json.substring(arrayStart, arrayEnd);
    }

    // this helper function only works if commas and dots and such cannot be in the names of users or expenses
    // TODO: Change this to be more robust?
    private static String[] splitObjects(String arrayContent) {
        if (arrayContent.trim().isEmpty()) return new String[0]; // if the array is empty, return an empty array
        
        // Remove outer brackets and split
        String content = arrayContent.trim();
        if (content.startsWith("[")) content = content.substring(1);
        if (content.endsWith("]")) content = content.substring(0, content.length() - 1);
        
        return content.split("(?<=})\\s*,\\s*(?=\\{)");
    }

    // helper function to extract a string value based on the "key" name (either id, name or paidBy)
    private static String extractString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern); // we look for this substring and find its index in the string
        if (start == -1) return ""; // in case we dont find it
        
        start += pattern.length(); // we move the start index to the start of the value after the key name
        int end = json.indexOf("\"", start); // the end is at the next quotation mark
        if (end == -1) return "";
        
        return json.substring(start, end); // we return the substring between start and end. This should be the value we want
    }
    // this helper function is like the one above, but for values like booleans (values not in quotation marks)
    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":"; // same as above, w/o the quotation marks after the colon
        int start = json.indexOf(pattern);
        if (start == -1) return "";
        
        start += pattern.length(); // ^^
        
        // Moves start to after the whitespace after the colon (after key)
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) start++;
        
        // Find end of the value (comma, brace, or end)
        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']') break;
            end++;
        } // we get an end to the value. This is used with the start to extract the value:
        return json.substring(start, end).trim();

        //TODO: Commas in string values will break this logic. Should be fixed boys. 
    }

    // Here we take the pool object and decompose it into a JSON string that can be written to file.
    private static String toJson(Pool pool) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":\"").append(pool.getId()).append("\",");
        sb.append("\"name\":\"").append(pool.getName()).append("\",");

        // We further decompose the users list in the pool object
        sb.append("\"users\":[");
        for (int i = 0; i < pool.getUsers().size(); i++) {
            User u = pool.getUsers().get(i);
            sb.append("{\"id\":\"").append(u.getId()).append("\",");
            sb.append("\"name\":\"").append(u.getName()).append("\"}");
            if (i < pool.getUsers().size() - 1) sb.append(",");
        }
        sb.append("],");

        // Same goes for expenses list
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