package com.example.sonnenplatzerl.entities;

import com.example.sonnenplatzerl.enums.OutlineStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.Geometry;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PendingOutline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "locale_id", nullable = false)
    private Locale locale;

    @Column(columnDefinition = "geometry(Geometry, 4326)")
    private Geometry outline;

    @Enumerated(EnumType.STRING)
    private OutlineStatus status;

}
