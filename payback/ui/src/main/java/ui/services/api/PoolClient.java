package ui.services.api;

import java.io.IOException;
import java.util.List;

public interface PoolClient {
    void createPool(String name, List<String> participants) throws IOException, InterruptedException;
}
