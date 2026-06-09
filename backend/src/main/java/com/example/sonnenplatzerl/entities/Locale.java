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
    private Point location;     //use for Marker
    @Column(columnDefinition = "geometry(Geometry, 4326)")  //coordinates reference system WGS 84, OpenStreetMap uses this
    private Geometry outline; //outline = null ->locale has only two coordinates, no polygone //Geometry allows Polygone, MultiPolygone and simple set of coordinates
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
