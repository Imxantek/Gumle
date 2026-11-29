package com.example.gumle.Game;

import com.example.gumle.Entities.StatusEnum;

import java.util.List;

public record GameStateResponse(
        StatusEnum status,
        List<GuessResult> guesses,
        String solution
) {}