package server.service;

import core.FileHandler;
import core.Pool;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class PoolService {

  public List<Pool> getAllPools() throws IOException {
    return FileHandler.loadPools();
  }

  public Pool createPool(Pool pool) throws IOException {
    // Save using existing core persistence
    FileHandler.savePool(pool);
    return pool;
  }
}
