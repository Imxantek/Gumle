package com.example.gumle.Game;

import java.util.List;

public record GuessResult(String word, List<LetterState> evaluation) {}