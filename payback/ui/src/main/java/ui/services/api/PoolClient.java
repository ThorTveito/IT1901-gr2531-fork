package ui.services.api;

import core.Pool;
import java.io.IOException;
import java.util.List;

/**
 * Defines the operations available for interacting with pools,
 * either locally or via a REST API.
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

    /**
     * Retrieves all pools from the backend (both active and inactive).
     *
     * @return list of pools retrieved from the server
     * @throws IOException if the request fails or parsing fails
     * @throws InterruptedException if the request is interrupted
     */
    List<Pool> getPools() throws IOException, InterruptedException;

    void updatePool(core.Pool pool)
        throws IOException, InterruptedException;
}
