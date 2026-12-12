package io.github.fireworks1602.closetos.repositories;

import io.github.fireworks1602.closetos.models.Clothes;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClothesRepository extends JpaRepository<Clothes, Long> {

    List<Clothes> findByIsEquipped(boolean isEquipped);
}
