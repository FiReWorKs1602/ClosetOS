package io.github.fireworks1602.closetos.controllers;

import io.github.fireworks1602.closetos.services.FileStorageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.github.fireworks1602.closetos.models.Clothes;
import io.github.fireworks1602.closetos.repositories.ClothesRepository;
import java.util.List;



@RestController
@RequestMapping("/api/clothes")
@CrossOrigin(origins = "*")
public class ClothesController {
    private final ClothesRepository clothesRepository;
    private final FileStorageService fileStorageService;

    // Spring will automatically inject the ClothesRepository bean into this
    // constructor
    public ClothesController(ClothesRepository clothesRepository, FileStorageService fileStorageService) {
        this.clothesRepository = clothesRepository;
        this.fileStorageService = fileStorageService;
    }

    /**
     * getAllClothes: returns a list of all clothes in the database.
     * GET: http://localhost:8080/api/clothes
     */
    @GetMapping
    public List<Clothes> getAllClothes() {
        return clothesRepository.findAll();
    }

    /**
     * getEquippedClothes: returns a list of all equipped clothes in the database.
     * GET: http://localhost:8080/api/clothes/equipped
     */
    @GetMapping("/equipped")
    public List<Clothes> getEquippedClothes() {
        return clothesRepository.findByIsEquipped(true);
    }

    /**
     * addClothes: adds a new clothes item to the database.
     * POST: http://localhost:8080/api/clothes
     */
    @PostMapping
    public Clothes addClothe(@RequestParam("file") MultipartFile file) {
        try {
            String imgUrl = fileStorageService.saveImage(file);
            
            int slashIndex = imgUrl.lastIndexOf('/');
            int dotIndex = imgUrl.lastIndexOf('.');
            String defaultName = (dotIndex > slashIndex)
                    ? imgUrl.substring(slashIndex + 1, dotIndex)
                    : imgUrl.substring(slashIndex + 1);

            
            Clothes newClothe = new Clothes(null, defaultName, null, null, null, imgUrl, false);
            return clothesRepository.save(newClothe);
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    
    @PutMapping("/{id}")
    public Clothes updateClothe(
        @PathVariable("id") Long id,
        @RequestBody Clothes updatedClothe
    ) {
        Clothes thisClothe = clothesRepository.findById(id).orElseThrow(() -> new RuntimeException("Clothe not found with id " + id));
        thisClothe.setName(updatedClothe.getName());
        thisClothe.setColor(updatedClothe.getColor());
        thisClothe.setSize(updatedClothe.getSize());
        thisClothe.setCategory(updatedClothe.getCategory());
        clothesRepository.save(thisClothe);
        return thisClothe;
    }
    

}
