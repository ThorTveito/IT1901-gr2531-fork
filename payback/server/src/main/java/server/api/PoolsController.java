
/**
 * REST controller for managing Pool resources.
 * 
 * <p>Provides endpoints for creating, retrieving, updating, and settling pools.
 * All endpoints are available under the /api/pools path.
 */

package server.api;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import core.Pool;
import core.Settler;
import core.Transaction;
import jakarta.validation.Valid;
import server.api.dto.CreatePoolRequest;
import server.service.PoolService;

/**
 * REST controller for Pool management in the Payback application.
 */
@RestController
@RequestMapping("/api/pools")
public class PoolsController {

    private final PoolService poolService;

  /**
   * Constructs a PoolsController with the given PoolService.
   *
   * @param poolService the PoolService to use for business logic
   */
  public PoolsController(PoolService poolService) {
    this.poolService = poolService;
  }


    /**
     * Retrieves all pools.
     *
     * @return a list of all Pool objects
     * @throws ResponseStatusException if loading pools fails
     */
    @GetMapping
    public List<Pool> getAll() {
      try {
        return poolService.getAll();
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
        "Failed to load pools", e);
      }
    }


    /**
     * Creates a new pool with the given request data.
     *
     * @param req the CreatePoolRequest containing pool name and participants
     * @return the created Pool wrapped in a ResponseEntity
     * @throws ResponseStatusException if saving fails
     */
    @PostMapping
    public ResponseEntity<Pool> create(@RequestBody @Valid CreatePoolRequest req) {
      try {
        Pool pool = poolService.create(req.getName(), req.getParticipants());
        return ResponseEntity.created(URI.create("/api/pools/" + pool.getId())).body(pool);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
        "Failed to save pool", e);
      }
    }


    /**
     * Retrieves a pool by its unique ID.
     *
     * @param id the pool's unique identifier
     * @return the Pool wrapped in a ResponseEntity, or 404 if not found
     * @throws ResponseStatusException if loading fails
     */
    @GetMapping("/{id}")
    public ResponseEntity<Pool> getById(@PathVariable String id) {
      try {
        Pool pool = poolService.getById(id);
        if (pool == null) {
          return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pool);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
        "Failed to load pool", e);
      }
    }


    /**
     * Updates an existing pool.
     *
     * @param id the pool's unique identifier (must match the pool object's ID)
     * @param pool the Pool object with updated data
     * @return the updated Pool wrapped in a ResponseEntity
     * @throws ResponseStatusException if the pool does not exist or saving fails
     */
    @PutMapping("/{id}")
    public ResponseEntity<Pool> update(@PathVariable String id, @RequestBody Pool pool) {
      try {
        // Ensure the ID in the path matches the ID in the body
        if (!id.equals(pool.getId())) {
          throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
          "Pool ID in path does not match pool ID in body");
        }
        Pool updated = poolService.update(pool);
        return ResponseEntity.ok(updated);
      } catch (IllegalArgumentException e) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
        "Failed to update pool", e);
      }
    }


    /**
     * Settles all outstanding transactions in a pool and marks it as inactive.
     *
     * @param id the pool's unique identifier
     * @return a list of settlement transactions wrapped in a ResponseEntity
     * @throws ResponseStatusException if the pool does not exist or settlement fails
     */
    @PostMapping("/{id}/settle")
    public ResponseEntity<ArrayList<Transaction>> settlePool(@PathVariable String id) {
      try {
        Pool pool = poolService.getById(id);
        if (pool == null) {
          return ResponseEntity.notFound().build();
        }

        pool.getTransactions().clear(); 
        
        Settler settler = new Settler(pool);
        ArrayList<Transaction> settlements = settler.settle();

        pool.setActive(false);
        pool.setTransactions(settlements);
        poolService.update(pool);
        
        return ResponseEntity.ok(settlements);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
        "Failed to settle pool", e);
      }
    }
}
