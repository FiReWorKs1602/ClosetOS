package io.github.fireworks1602.closetos.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import io.github.fireworks1602.closetos.models.Closet;

public interface ClosetRepository extends JpaRepository<Closet, Long> {
    
}
