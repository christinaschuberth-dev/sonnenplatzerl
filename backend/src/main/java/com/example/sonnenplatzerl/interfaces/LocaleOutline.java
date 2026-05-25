package com.example.sonnenplatzerl.interfaces;

import org.locationtech.jts.geom.Geometry;

// Interface: a contract that defines method signatures without implementation.
// Spring Data automatically creates the implementation at runtime.
public interface LocaleOutline {

  Integer getLocaleId();
  org.geolatte.geom.Geometry getOutline();
  Double getCenterLat();
  Double getCenterLng();

}