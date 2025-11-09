
/**
 * Repository class for managing Pool persistence.
 * 
 * <p>Provides methods to load and save Pool objects using the FileHandler utility.
 * Annotated as a Spring {@code @Repository} for dependency injection.
 */

package server.persistence;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Repository;

import core.Pool;
import persistence.FileHandler;


/**
 * Repository for Pool domain objects, backed by file storage.
 */
@Repository
public class PoolRepository {

  /**
   * Loads all pools from persistent storage.
   *
   * @return a list of all Pool objects
   * @throws IOException if loading fails
   */
  public List<Pool> findAll() throws IOException {
    return FileHandler.loadPools();
  }

  /**
   * Saves the given pool to persistent storage.
   *
   * @param pool the Pool to save
   * @throws IOException if saving fails
   */
  public void save(Pool pool) throws IOException {
    FileHandler.savePool(pool);
  }
}