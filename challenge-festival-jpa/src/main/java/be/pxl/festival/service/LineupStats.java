package be.pxl.festival.service;

import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;

import java.util.Map;

public record LineupStats(int numberOfActs,
                          double totalFee,
                          String longestSet,
                          Map<FestivalDay, Double> feePerDay,    // bonus
                          Map<Genre, Long> actsPerGenre) {       // bonus
}
