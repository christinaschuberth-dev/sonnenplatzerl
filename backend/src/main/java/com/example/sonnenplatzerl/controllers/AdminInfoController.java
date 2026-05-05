package com.example.sonnenplatzerl.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminInfoController {
  @GetMapping
  public String securedInfo() { return "info nur für Admin user";}
}
