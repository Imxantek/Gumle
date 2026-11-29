package com.example.gumle.Entities;


import lombok.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name="Games")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Game {
    @EmbeddedId
    @Builder.Default
    private GameID gameID = new GameID();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("word")
    @JoinColumn(name = "word", nullable = false)
    private Word word;

    @Column(name="date_played", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDate datePlayed;

    @Column(name = "guess1", length = 5)
    private String guess1;
    @Column(name = "guess2", length = 5)
    private String guess2;
    @Column(name = "guess3", length = 5)
    private String guess3;
    @Column(name = "guess4", length = 5)
    private String guess4;
    @Column(name = "guess5", length = 5)
    private String guess5;
    @Column(name = "guess6", length = 5)
    private String guess6;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15, nullable = false)
    @Builder.Default
    private StatusEnum status = StatusEnum.IN_PROGRESS;
}
