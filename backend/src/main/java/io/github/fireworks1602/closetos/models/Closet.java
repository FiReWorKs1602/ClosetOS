package io.github.fireworks1602.closetos.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Closet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String location;

    // A closet contains many Clothes
    @OneToMany
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Clothes> clothes;

    // A closet can contain many sub-closets
    @OneToMany
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Closet> subClosets;
}
