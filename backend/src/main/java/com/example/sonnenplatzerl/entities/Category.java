package com.example.sonnenplatzerl.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private int categoryId;
    @Column(nullable = false)
    private String name;
    @OneToMany(mappedBy = "category")
    private List<Locale> locales;
    @OneToMany(mappedBy = "pinCategory")
    private List<PersonalPin> personalPins;
}
