package com.example.sonnenplatzerl.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    //TODO beim Merge: ManyToMany Beziehung zwischen User und Locale
}
