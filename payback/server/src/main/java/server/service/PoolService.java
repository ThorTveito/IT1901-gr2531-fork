package server.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import core.Pool;
import core.User;
import server.persistence.PoolRepository;

@Service
public class PoolService {
  private final PoolRepository repo;

  public PoolService(PoolRepository repo) {
    this.repo = repo;
  }

  public List<Pool> getAll() throws IOException {
    return repo.findAll();
  }

  public Pool getById(String id) throws IOException {
    return repo.findAll().stream()
        .filter(pool -> pool.getId().equals(id))
        .findFirst()
        .orElse(null);
  }

  public void save(Pool pool) throws IOException {
    repo.save(pool);
  }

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

  // --- ADD THIS ---
  public Pool create(String name, List<String> participantNames) throws IOException {
    List<User> users = participantNames.stream()
        .map(n -> new User(UUID.randomUUID().toString(), n))
        .collect(Collectors.toList());

    Pool pool = new Pool(UUID.randomUUID().toString(), name, users);
    repo.save(pool);
    return pool;
  }
}
