package server.api;

import core.Pool;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.api.dto.CreatePoolRequest;
import server.service.PoolService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.io.IOException;
import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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
}
