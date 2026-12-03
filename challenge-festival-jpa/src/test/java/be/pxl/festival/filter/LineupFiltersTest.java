package be.pxl.festival.filter;

import be.pxl.festival.model.Act;
import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;
import be.pxl.festival.model.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineupFiltersTest {

    private Act act;

    @BeforeEach
    void setUp() {
        act = new Act("Test Band", Genre.ROCK, Stage.MAIN, FestivalDay.SATURDAY, LocalTime.of(21, 0), 60, 1000, true);
    }

    @Test
    void byDayMatchesOnlyThatDay() {
        assertTrue(LineupFilters.byDay(FestivalDay.SATURDAY).test(act));
        assertFalse(LineupFilters.byDay(FestivalDay.SUNDAY).test(act));
    }

    @Test
    void predicatesCanBeCombined() {
        assertTrue(LineupFilters.byGenre(Genre.ROCK).and(LineupFilters.isHeadliner()).test(act));
        assertFalse(LineupFilters.byGenre(Genre.ROCK).and(LineupFilters.startsAfter(LocalTime.of(22, 0))).test(act));
    }

    @Test
    void posterLineShowsTimeStageNameGenreAndStar() {
        assertEquals("21:00 | MAIN | Test Band (ROCK) ★", LineupFilters.POSTER_LINE.apply(act));
    }
}
