package io.github.fireworks1602.closetos;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.github.fireworks1602.closetos.models.Clothes;
import io.github.fireworks1602.closetos.repositories.ClothesRepository;

@SpringBootApplication
public class ClosetOsApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClosetOsApplication.class, args);
	}

	@Bean
    public CommandLineRunner initDatabase(ClothesRepository repository) {
        return args -> {
            // Check if database is empty to avoid duplicating data every restart
            if (repository.count() == 0) {
                repository.save(new Clothes(null, "White T-Shirt", "White", "M", "Tops",null, false));
                repository.save(new Clothes(null, "Blue Jeans", "Blue", "32", "Bottoms", null,true));
                repository.save(new Clothes(null, "Sneakers", "Black", "10", "Shoes", null,false));
                System.out.println("Dummy data added to database!");
            }
        };
    }

}
