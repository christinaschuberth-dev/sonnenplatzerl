package com.example.sonnenplatzerl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SonnenPlatzerlApplication {

  public static void main(String[] args) {
    SpringApplication.run(SonnenPlatzerlApplication.class, args);
  }

}
