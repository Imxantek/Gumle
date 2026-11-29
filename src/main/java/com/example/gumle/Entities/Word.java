package com.example.gumle.Entities;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name="Words")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Word {
    @Id
    @Column(name="word", length=5)
    private String word;

    @Column(name="last_played", unique = true)
    private LocalDate lastPlayed;
}
