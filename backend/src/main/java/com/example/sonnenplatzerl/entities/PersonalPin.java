package com.example.sonnenplatzerl.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonalPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private int personalPinId;
    @Column(nullable = false)
    private String localeName;
    @Column(columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point location;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category pinCategory;
}
