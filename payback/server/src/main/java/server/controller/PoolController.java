package server.controller;

import core.Pool;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import server.service.PoolService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/pools")
@CrossOrigin // optional, useful if a web/ui client calls from another origin
public class PoolController {

  private final PoolService poolService;

  public PoolController(PoolService poolService) {
    this.poolService = poolService;
  }

  // GET /api/pools
  @GetMapping
  public List<Pool> getPools() throws IOException {
    return poolService.getAllPools();
  }

  // POST /api/pools (accepts a Pool JSON; you can replace with a CreatePoolRequest DTO later)
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Pool create(@RequestBody Pool pool) throws IOException {
    return poolService.createPool(pool);
  }
}
