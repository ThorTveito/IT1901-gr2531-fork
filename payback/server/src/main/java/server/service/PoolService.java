/**
 * Service class for managing Pool domain objects.
 * Handles business logic for creating, retrieving, updating, and saving pools.
 * Delegates persistence operations to the PoolRepository.
 */

package server.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import core.Pool;
import core.User;
import server.persistence.PoolRepository;

/**
 * Service for pool-related operations such as creation, retrieval, and update.
 */
@Service
public class PoolService {

  private final PoolRepository repo;

  /**
   * Constructs a PoolService with the given repository.
   *
   * @param repo the PoolRepository to use for persistence
   */
  public PoolService(PoolRepository repo) {
    this.repo = repo;
  }

  /**
   * Retrieves all pools from the repository.
   *
   * @return a list of all Pool objects
   * @throws IOException if loading pools fails
   */
  public List<Pool> getAll() throws IOException {
    return repo.findAll();
  }

  /**
   * Retrieves a pool by its unique ID.
   *
   * @param id the pool's unique identifier
   * @return the Pool with the given ID, or null if not found
   * @throws IOException if loading pools fails
   */
  public Pool getById(String id) throws IOException {
    return repo.findAll().stream()
        .filter(pool -> pool.getId().equals(id))
        .findFirst()
        .orElse(null);
  }

  /**
   * Saves the given pool to the repository.
   *
   * @param pool the Pool to save
   * @throws IOException if saving fails
   */
  public void save(Pool pool) throws IOException {
    repo.save(pool);
  }

  /**
   * Updates an existing pool in the repository.
   *
   * @param pool the Pool with updated data
   * @return the updated Pool
   * @throws IOException if saving fails
   * @throws IllegalArgumentException if the pool does not exist
   */
  public Pool update(Pool pool) throws IOException {
    // First check if pool exists
    Pool existing = getById(pool.getId());
    if (existing == null) {
      throw new IllegalArgumentException("Pool not found with id: " + pool.getId());
    }
    // Save the updated pool
    repo.save(pool);
    return pool;
  }

  /**
   * Creates a new pool with the given name and participant names. Each
   * participant is assigned a unique user ID.
   *
   * @param name the name of the pool
   * @param participantNames the list of participant names
   * @return the created Pool
   * @throws IOException if saving fails
   */
  public Pool create(String name, List<String> participantNames) throws IOException {
    List<User> users = participantNames.stream()
        .map(n -> new User(UUID.randomUUID().toString(), n))
        .collect(Collectors.toList());

    Pool pool = new Pool(UUID.randomUUID().toString(), name, users);
    repo.save(pool);
    return pool;
  }
}