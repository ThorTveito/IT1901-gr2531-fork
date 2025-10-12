package server.persistence;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Repository;

import core.Pool;
import persistence.FileHandler; // from your persistence module

@Repository
public class PoolRepository {

  public List<Pool> findAll() throws IOException {
    return FileHandler.loadPools();
  }

  public void save(Pool pool) throws IOException {
    FileHandler.savePool(pool);
  }
}