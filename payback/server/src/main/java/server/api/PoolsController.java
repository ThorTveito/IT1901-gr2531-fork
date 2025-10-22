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
@RestController
@RequestMapping("/api/pools")
public class PoolsController {

    private final PoolService poolService;

    public PoolsController(PoolService poolService) {
        this.poolService = poolService;
    }

    @GetMapping
    public List<Pool> getAll() {
      try {
        return poolService.getAll();
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to load pools", e);
      }
    }

    @PostMapping
    public ResponseEntity<Pool> create(@RequestBody @Valid CreatePoolRequest req) {
      try {
        Pool pool = poolService.create(req.getName(), req.getParticipants());
        return ResponseEntity.created(URI.create("/api/pools/" + pool.getId())).body(pool);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save pool", e);
      }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pool> getById(@PathVariable String id) {
      try {
        Pool pool = poolService.getById(id);
        if (pool == null) {
          return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pool);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to load pool", e);
      }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pool> update(@PathVariable String id, @RequestBody Pool pool) {
      try {
        // Ensure the ID in the path matches the ID in the body
        if (!id.equals(pool.getId())) {
          throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pool ID in path does not match pool ID in body");
        }
        Pool updated = poolService.update(pool);
        return ResponseEntity.ok(updated);
      } catch (IllegalArgumentException e) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
      } catch (IOException e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update pool", e);
      }
    }

    @PostMapping("/{id}/settle")
    public ResponseEntity<ArrayList<Transaction>> settlePool(@PathVariable String id){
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
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to settle pool", e);
      }
    }
}
