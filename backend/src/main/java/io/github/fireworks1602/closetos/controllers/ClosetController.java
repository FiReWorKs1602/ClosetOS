package io.github.fireworks1602.closetos.controllers;

import org.springframework.web.bind.annotation.*;
import io.github.fireworks1602.closetos.repositories.ClosetRepository;
import io.github.fireworks1602.closetos.models.Closet;

import java.util.List;

@RestController
@RequestMapping("/api/closet")
@CrossOrigin(origins = "*")
public class ClosetController {
    private final ClosetRepository closetRepository;

    public ClosetController(ClosetRepository closetRepository) {
        this.closetRepository = closetRepository;
    }

    /**
     * getAllClosets: returns a list of all closets in the database.
     * http://localhost:8080/api/closet
     */
    @GetMapping
    public List<Closet> getAllClosets() {
        return closetRepository.findAll();
    }

    /**
     * addCloset: adds a new closet to the database.
     * POST: http://localhost:8080/api/closet
     */ 
    @PostMapping
    public Closet addCloset(@RequestBody Closet newCloset) {
        return closetRepository.save(newCloset);
    }
}
