package be.pxl.festival.filter;

import be.pxl.festival.model.Act;
import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;
import be.pxl.festival.model.Stage;

import java.time.LocalTime;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Herbruikbare lambda's voor de line-up.
 */
public final class LineupFilters {

    private LineupFilters() {
    }

    public static Predicate<Act> byDay(FestivalDay day) {
        return act -> act.getDay() == day;
    }

    public static Predicate<Act> byGenre(Genre genre) {
        return act -> act.getGenre() == genre;
    }

    public static Predicate<Act> byStage(Stage stage) {
        return act -> act.getStage() == stage;
    }

    public static Predicate<Act> isHeadliner() {
        return Act::isHeadliner;
    }

    public static Predicate<Act> startsAfter(LocalTime time) {
        return act -> act.getStartTime().isAfter(time);
    }

    /** "21:30 | MAIN | The Velvet Owls (INDIE) ★" — ★ alleen bij een headliner. */
    public static final Function<Act, String> POSTER_LINE =
            act -> act.getStartTime() + " | " + act.getStage() + " | " + act.getName()
                    + " (" + act.getGenre() + ")" + (act.isHeadliner() ? " ★" : "");
}
