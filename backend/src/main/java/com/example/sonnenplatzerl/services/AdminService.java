package com.example.sonnenplatzerl.services;

import com.example.sonnenplatzerl.dtos.responseDTO.PendingOutlineResponseDTO;
import com.example.sonnenplatzerl.enums.OutlineStatus;
import com.example.sonnenplatzerl.entities.PendingOutline;
import com.example.sonnenplatzerl.mapper.LocaleMap;
import com.example.sonnenplatzerl.repositories.LocaleJpaRepository;
import com.example.sonnenplatzerl.repositories.PendingOutlineJpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final PendingOutlineJpaRepository pendingOutlineRepository;
    private final LocaleJpaRepository localeRepository;
    private final LocaleMap localeMapper;

    public AdminService(PendingOutlineJpaRepository pendingOutlineRepository, LocaleJpaRepository localeRepository, LocaleMap localeMapper) {
        this.pendingOutlineRepository = pendingOutlineRepository;
        this.localeRepository = localeRepository;
        this.localeMapper = localeMapper;
    }

    public List<PendingOutlineResponseDTO> getPendingOutlines() {
        return pendingOutlineRepository.findByStatus(OutlineStatus.PENDING)
                .stream()
                .map(p -> new PendingOutlineResponseDTO(
                        p.getId(),
                        p.getLocale().getLocaleId(),
                        p.getLocale().getName(),
                        localeMapper.localeToGeoJson(p.getOutline())
                ))
                .toList();
    }

  public void approveOutline(int id) {
    PendingOutline pending = pendingOutlineRepository.findById(id).orElseThrow();

    org.locationtech.jts.geom.Geometry jtsGeometry = pending.getOutline();
    org.locationtech.jts.geom.Point centroid = jtsGeometry.getCentroid();

    pending.getLocale().setOutline(jtsGeometry);
    //calc center Lat and Long for polygon
    pending.getLocale().setCenterLat(centroid.getY());
    pending.getLocale().setCenterLng(centroid.getX());

    localeRepository.save(pending.getLocale());
    pendingOutlineRepository.delete(pending); //TODO vielleicht hier: deleteById??
  }

    public void rejectOutline(int id) {
        pendingOutlineRepository.deleteById(id);
    }
}
