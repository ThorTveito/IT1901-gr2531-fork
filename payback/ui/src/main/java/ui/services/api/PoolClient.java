package ui.services.api;

import java.io.IOException;
import java.util.List;

/**
 * Interface for pool management clients.
 *
 * <p>Provides an abstraction for creating pools, allowing different implementations
 */
public interface PoolClient {

    /**
     * Creates a new pool with the given name and participants.
     *
     * @param name the name of the pool
     * @param participants the list of participant names
     * @throws IOException if the request fails or the server returns an error
     * @throws InterruptedException if the request is interrupted
     */
    void createPool(String name, List<String> participants) 
                throws IOException, InterruptedException;
}
