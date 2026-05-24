package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.enums.OutlineStatus;
import com.example.sonnenplatzerl.entities.PendingOutline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PendingOutlineJpaRepository extends JpaRepository<PendingOutline, Integer> {
    List<PendingOutline> findByStatus(OutlineStatus status);
}
