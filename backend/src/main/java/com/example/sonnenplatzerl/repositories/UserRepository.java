package com.example.sonnenplatzerl.repositories;

import com.example.sonnenplatzerl.entities.User;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Integer> {
  //has to be optional because the exception won't give back a User
  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

}

