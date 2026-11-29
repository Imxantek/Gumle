package com.example.gumle.Entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
@EqualsAndHashCode
public class GameID implements Serializable {
    @Column(name="uuid", length = 45)
    private String uuid;

    @Column(name = "word", length = 5)
    private String word;
}