package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import core.Pool;

/**
 * Handles file operations for reading and writing pool data to/from JSON files.
 * Manages persistence of pool information in the file system.
 */
public class FileHandler {
    private static final Path FILE_PATH = getDataPath();
    
    /**
     * Gets the path to the data directory for the persistence module.
     * This ensures files are saved in the persistence module's data directory
     * regardless of where the application is run from.
     */
    private static Path getDataPath() {
        // Get the current working directory
        Path currentDir = Paths.get("").toAbsolutePath();
        
        // If we're running from UI module, go up to payback root then to persistence
        if (currentDir.endsWith("ui")) {
            return currentDir.getParent().resolve("persistence").resolve("data").resolve("Active_pools.json");
        }
        // If we're running from payback root, go to persistence
        else if (currentDir.endsWith("payback")) {
            return currentDir.resolve("persistence").resolve("data").resolve("Active_pools.json");
        }
        // If we're running from persistence module
        else if (currentDir.endsWith("persistence")) {
            return currentDir.resolve("data").resolve("Active_pools.json");
        }
        // Default fallback - create data directory in current location
        else {
            return Path.of("data", "Active_pools.json");
        }
    }
    
    // Jackson ObjectMapper for JSON serialization/deserialization
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT); // Makes JSON pretty-printed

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
        
        // Check if a pool with this ID already exists
        boolean updated = false;
        for (int i = 0; i < pools.size(); i++) {
            if (pools.get(i).getId().equals(pool.getId())) {
                pools.set(i, pool); // Replace the existing pool
                updated = true;
                break;
            }
        }
        
        // If pool doesn't exist, add it as new
        if (!updated) {
            pools.add(pool);
        }
        
        // Utilizing Jackson to write the list of pools to the JSON file
        objectMapper.writeValue(Files.newBufferedWriter(FILE_PATH, StandardCharsets.UTF_8,  
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING), pools);
    }

    /**
     * Loads all pools from the JSON file and returns them as a list.
     * If the file doesn't exist or is empty/whitespace-only, returns an empty list.
     * 
     * @return a list of all pools stored in the file
     * @throws IOException if an I/O error occurs during file operations or JSON parsing fails
     */
    public static List<Pool> loadPools() throws IOException {
        if (!Files.exists(FILE_PATH)) {
            return new ArrayList<>();
        }

        try {
            // Check if file is empty or contains only whitespace
            String content = Files.readString(FILE_PATH).trim();
            if (content.isEmpty()) {
                return new ArrayList<>();
            }

            return objectMapper.readValue(FILE_PATH.toFile(), new TypeReference<List<Pool>>() {});
        } catch (com.fasterxml.jackson.databind.exc.MismatchedInputException e) {
            // Handle specific case where file contains no content to map (empty after trimming whitespace)
            // Only return empty list if the error message indicates "No content to map"
            if (e.getMessage() != null && e.getMessage().contains("No content to map due to end-of-input")) {
                return new ArrayList<>();
            }
            // Re-throw other MismatchedInputExceptions (like wrong JSON structure)
            throw new IOException("Failed to parse JSON from file: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing pool in the JSON file.
     * Finds the pool by ID and replaces it with the updated version.
     * If the pool doesn't exist, it will be added as a new pool.
     * 
     * @param updatedPool the pool with updated information
     * @throws IOException if an I/O error occurs during file operations
     * @throws IllegalArgumentException if pool is null
     */
    public static void updatePool(Pool updatedPool) throws IOException {
        if (updatedPool == null) {
            throw new IllegalArgumentException("Pool cannot be null");
        }
    
        Files.createDirectories(FILE_PATH.getParent());
        
        List<Pool> pools = loadPools();
        boolean found = false;
        
        for (int i = 0; i < pools.size(); i++) {
            if (pools.get(i).getId().equals(updatedPool.getId())) {
                pools.set(i, updatedPool);
                found = true;
                break;
            }
        }
        
        if (!found) {
            pools.add(updatedPool);
        }
        
        objectMapper.writeValue(Files.newBufferedWriter(FILE_PATH, StandardCharsets.UTF_8,  
        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING), pools);
    }
    
}