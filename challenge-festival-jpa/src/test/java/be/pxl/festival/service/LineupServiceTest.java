package be.pxl.festival.service;

import be.pxl.festival.exception.ActNotFoundException;
import be.pxl.festival.exception.HeadlinerConflictException;
import be.pxl.festival.model.Act;
import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;
import be.pxl.festival.model.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LineupServiceTest {

    private LineupService service;

    @BeforeEach
    void setUp() {
        service = new LineupService();   // 18 acts, 6 per dag
    }

    @Test
    void findByIdThrowsWhenUnknown() {
        assertThrows(ActNotFoundException.class, () -> service.findById(999L));
    }

    @Test
    void createAssignsNewId() {
        Act act = service.create(new Act("Nieuw", Genre.POP, Stage.CLUB, FestivalDay.FRIDAY, LocalTime.of(14, 0), 30, 0, false));
        assertNotNull(act.getId());
        assertEquals(19, service.findAll().size());
    }

    @Test
    void deleteUnknownThrows() {
        assertThrows(ActNotFoundException.class, () -> service.delete(999L));
    }

    @Test
    void secondHeadlinerOnSameDayAndStageIsRefused() {
        Act act = new Act("Nog een headliner", Genre.ROCK, Stage.MAIN, FestivalDay.FRIDAY, LocalTime.of(23, 0), 60, 1000, true);
        assertThrows(HeadlinerConflictException.class, () -> service.create(act));
    }

    @Test
    void posterIsSortedByStartTime() {
        List<String> poster = service.posterLines(FestivalDay.SATURDAY);
        assertEquals(6, poster.size());
        assertEquals("16:00 | MAIN | Lena & de Lichtjes (POP)", poster.get(0));
        assertEquals("23:30 | CLUB | Polar Pulse (ELECTRONIC)", poster.get(5));
    }

    @Test
    void delayShiftsOnlyThatStageOnThatDay() {
        List<Act> affected = service.delay(FestivalDay.FRIDAY, Stage.MAIN, 30);
        assertEquals(2, affected.size());
        assertEquals(LocalTime.of(18, 30), affected.get(0).getStartTime());
        assertEquals(LocalTime.of(19, 0), service.findById(9L).getStartTime());   // zaterdag MAIN blijft
    }

    @Test
    void statsSumsFeesAndFindsLongestSet() {
        LineupStats stats = service.stats();
        assertEquals(18, stats.numberOfActs());
        assertEquals(294500, stats.totalFee(), 0.001);
        assertEquals("DJ Mistral", stats.longestSet());
        assertEquals(84000, stats.feePerDay().get(FestivalDay.FRIDAY), 0.001);
    }
}
