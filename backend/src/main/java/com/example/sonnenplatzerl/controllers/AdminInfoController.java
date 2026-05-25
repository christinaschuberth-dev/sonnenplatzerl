package com.example.sonnenplatzerl.controllers;

import com.example.sonnenplatzerl.dtos.responseDTO.PendingOutlineResponseDTO;
import com.example.sonnenplatzerl.services.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")   //TODO: Pauline-Ich habe API hinzugefügt. Verwendest du das schon wo??
public class AdminInfoController {

  private final AdminService adminService;

  public AdminInfoController(AdminService adminService) {
    this.adminService = adminService;
  }

  @GetMapping
  public String securedInfo() { return "info nur für Admin user";}

  @GetMapping("/pendingOutlines")
  public ResponseEntity<List<PendingOutlineResponseDTO>> getPendingOutlines() {
    return new ResponseEntity<>(adminService.getPendingOutlines(), HttpStatus.OK);
  }

  @PutMapping("/pendingOutlines/{id}/approve")
  public ResponseEntity<Void> approveOutline(@PathVariable int id) {
    adminService.approveOutline(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping("/pendingOutlines/{id}")
  public ResponseEntity<Void> rejectOutline(@PathVariable int id) {
    adminService.rejectOutline(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
