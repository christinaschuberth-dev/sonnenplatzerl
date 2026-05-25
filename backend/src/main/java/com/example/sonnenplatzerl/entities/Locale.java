package com.example.sonnenplatzerl.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Locale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private int localeId;
    @Column(unique = true)
    private String osmId;
    @Column(columnDefinition = "geometry(Point, 4326)", nullable = false)
    private Point location;     //verwenden für Marker
    @Column(columnDefinition = "geometry(Geometry, 4326)")  //Koordinatenreferenzsystem WGS 84, OpenStreetMap verwendet das
    private Geometry outline; //outline = null sind lokale nur 2 koordinaten                              //Datentyp Geometry erlaubt Polygone, MultiPolygone und einzelne Koordinaten
    @Column(nullable = false)
    private String name;
    private String city;
    private String country;
    private String postcode;
    private String streetname;
    private String cuisine;
    private boolean wheelchair;
    private boolean outdoorSeating;
    private String websiteLink;
    private String email;

    @Column
    private Double centerLat;
    @Column
    private Double centerLng;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

}
