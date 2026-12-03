package be.pxl.festival.controller;

import be.pxl.festival.filter.LineupFilters;
import be.pxl.festival.model.Act;
import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;
import be.pxl.festival.model.Stage;
import be.pxl.festival.service.LineupService;
import be.pxl.festival.service.LineupStats;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.List;
import java.util.function.Predicate;

@RestController
@RequestMapping("/api/acts")
public class LineupController {

    private final LineupService lineupService;

    public LineupController(LineupService lineupService) {
        this.lineupService = lineupService;
    }

    // ---- niveau 1 ---------------------------------------------------------

    @GetMapping
    public List<Act> findAll(@RequestParam(required = false) FestivalDay day) {
        return day == null ? lineupService.findAll() : lineupService.findByDay(day);
    }

    @GetMapping("/{id}")
    public Act findById(@PathVariable Long id) {
        return lineupService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Act create(@Valid @RequestBody Act act) {
        return lineupService.create(act);
    }

    @PutMapping("/{id}")
    public Act update(@PathVariable Long id, @Valid @RequestBody Act act) {
        return lineupService.update(id, act);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        lineupService.delete(id);
    }

    // ---- niveau 3 ---------------------------------------------------------

    @GetMapping("/search")
    public List<Act> search(@RequestParam(required = false) FestivalDay day,
                            @RequestParam(required = false) Genre genre,
                            @RequestParam(required = false) Boolean headliner,
                            @RequestParam(required = false) LocalTime after) {
        Predicate<Act> predicate = act -> true;
        if (day != null) predicate = predicate.and(LineupFilters.byDay(day));
        if (genre != null) predicate = predicate.and(LineupFilters.byGenre(genre));
        if (headliner != null) predicate = predicate.and(headliner ? LineupFilters.isHeadliner() : LineupFilters.isHeadliner().negate());
        if (after != null) predicate = predicate.and(LineupFilters.startsAfter(after));
        return lineupService.filter(predicate);
    }

    @GetMapping("/poster")
    public List<String> poster(@RequestParam FestivalDay day) {
        return lineupService.posterLines(day);
    }

    @PostMapping("/delay")
    public List<Act> delay(@RequestParam FestivalDay day,
                           @RequestParam Stage stage,
                           @RequestParam int minutes) {
        return lineupService.delay(day, stage, minutes);
    }

    @GetMapping("/stats")
    public LineupStats stats() {
        return lineupService.stats();
    }
}
