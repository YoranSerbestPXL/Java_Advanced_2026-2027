package be.pxl.festival.service;

import be.pxl.festival.exception.ActNotFoundException;
import be.pxl.festival.exception.HeadlinerConflictException;
import be.pxl.festival.filter.LineupFilters;
import be.pxl.festival.model.Act;
import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Genre;
import be.pxl.festival.model.Stage;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class LineupService {

    private final Map<Long, Act> acts = new HashMap<>();
    private long nextId = 1;

    public LineupService() {
        // vrijdag
        add(new Act("Nova Kade", Genre.POP, Stage.MAIN, FestivalDay.FRIDAY, LocalTime.of(18, 0), 60, 12000, false));
        add(new Act("Brass Circus", Genre.JAZZ, Stage.MARQUEE, FestivalDay.FRIDAY, LocalTime.of(19, 30), 75, 6500, false));
        add(new Act("Kraak", Genre.ROCK, Stage.CLUB, FestivalDay.FRIDAY, LocalTime.of(20, 0), 45, 3000, false));
        add(new Act("The Velvet Owls", Genre.INDIE, Stage.MAIN, FestivalDay.FRIDAY, LocalTime.of(21, 30), 90, 45000, true));
        add(new Act("DJ Mistral", Genre.ELECTRONIC, Stage.CLUB, FestivalDay.FRIDAY, LocalTime.of(23, 0), 120, 8000, false));
        add(new Act("Saffron Skies", Genre.POP, Stage.MARQUEE, FestivalDay.FRIDAY, LocalTime.of(22, 0), 60, 9500, false));
        // zaterdag
        add(new Act("Lena & de Lichtjes", Genre.POP, Stage.MAIN, FestivalDay.SATURDAY, LocalTime.of(16, 0), 45, 5000, false));
        add(new Act("MC Grind", Genre.HIPHOP, Stage.MARQUEE, FestivalDay.SATURDAY, LocalTime.of(18, 30), 60, 15000, false));
        add(new Act("Echo Valley", Genre.ROCK, Stage.MAIN, FestivalDay.SATURDAY, LocalTime.of(19, 0), 75, 22000, false));
        add(new Act("Jazzkollektiv 9", Genre.JAZZ, Stage.CLUB, FestivalDay.SATURDAY, LocalTime.of(20, 0), 60, 4000, false));
        add(new Act("Rooftop Riot", Genre.ROCK, Stage.MAIN, FestivalDay.SATURDAY, LocalTime.of(22, 0), 90, 60000, true));
        add(new Act("Polar Pulse", Genre.ELECTRONIC, Stage.CLUB, FestivalDay.SATURDAY, LocalTime.of(23, 30), 120, 11000, false));
        // zondag
        add(new Act("Indigo Tide", Genre.INDIE, Stage.MARQUEE, FestivalDay.SUNDAY, LocalTime.of(15, 0), 45, 4500, false));
        add(new Act("Mira Solé", Genre.POP, Stage.MAIN, FestivalDay.SUNDAY, LocalTime.of(17, 0), 60, 18000, false));
        add(new Act("Bassmatik", Genre.ELECTRONIC, Stage.CLUB, FestivalDay.SUNDAY, LocalTime.of(18, 0), 90, 7000, false));
        add(new Act("Gloria Static", Genre.INDIE, Stage.MARQUEE, FestivalDay.SUNDAY, LocalTime.of(19, 0), 60, 8500, false));
        add(new Act("The Midnight Bakers", Genre.HIPHOP, Stage.MAIN, FestivalDay.SUNDAY, LocalTime.of(21, 0), 90, 52000, true));
        add(new Act("Low Tide Club", Genre.JAZZ, Stage.CLUB, FestivalDay.SUNDAY, LocalTime.of(21, 30), 60, 3500, false));
    }

    private void add(Act act) {
        act.setId(nextId++);
        acts.put(act.getId(), act);
    }

    /** Vaste volgorde: eerst dag, dan startuur. */
    private static final Comparator<Act> CHRONOLOGICAL =
            Comparator.comparing(Act::getDay).thenComparing(Act::getStartTime);

    public List<Act> findAll() {
        return new ArrayList<>(acts.values());
    }

    // ---- niveau 1 ---------------------------------------------------------

    public Act findById(Long id) {
        // Supplier: de lambda maakt de exception pas aan als er niets gevonden is
        return Optional.ofNullable(acts.get(id))
                .orElseThrow(() -> new ActNotFoundException(id));
    }

    public List<Act> findByDay(FestivalDay day) {
        return filter(LineupFilters.byDay(day));
    }

    public Act create(Act act) {
        checkHeadliner(act, null);
        add(act);
        return act;
    }

    public Act update(Long id, Act changed) {
        Act act = findById(id);
        checkHeadliner(changed, id);
        act.setName(changed.getName());
        act.setGenre(changed.getGenre());
        act.setStage(changed.getStage());
        act.setDay(changed.getDay());
        act.setStartTime(changed.getStartTime());
        act.setDurationMinutes(changed.getDurationMinutes());
        act.setFee(changed.getFee());
        act.setHeadliner(changed.isHeadliner());
        return act;
    }

    public void delete(Long id) {
        if (acts.remove(id) == null) {
            throw new ActNotFoundException(id);
        }
    }

    // ---- niveau 2 (uitdaging): één headliner per dag en podium ------------

    private void checkHeadliner(Act act, Long ownId) {
        if (!act.isHeadliner()) {
            return;
        }
        Predicate<Act> sameSlot = LineupFilters.isHeadliner()
                .and(LineupFilters.byDay(act.getDay()))
                .and(LineupFilters.byStage(act.getStage()))
                .and(other -> !other.getId().equals(ownId));
        if (acts.values().stream().anyMatch(sameSlot)) {
            throw new HeadlinerConflictException(act.getDay(), act.getStage());
        }
    }

    // ---- niveau 3: lambda's ------------------------------------------------

    public List<Act> filter(Predicate<Act> predicate) {
        return acts.values().stream()
                .filter(predicate)
                .sorted(CHRONOLOGICAL)
                .toList();
    }

    public List<String> posterLines(FestivalDay day) {
        return findByDay(day).stream()
                .map(LineupFilters.POSTER_LINE)
                .toList();
    }

    public List<Act> delay(FestivalDay day, Stage stage, int minutes) {
        Consumer<Act> shift = act -> act.setStartTime(act.getStartTime().plusMinutes(minutes));
        List<Act> affected = filter(LineupFilters.byDay(day).and(LineupFilters.byStage(stage)));
        affected.forEach(shift);
        return affected;
    }

    public LineupStats stats() {
        List<Act> all = findAll();
        double totalFee = all.stream().mapToDouble(Act::getFee).sum();
        String longestSet = all.stream()
                .max(Comparator.comparingInt(Act::getDurationMinutes))
                .map(Act::getName)
                .orElse("-");
        // bonus
        Map<FestivalDay, Double> feePerDay = all.stream()
                .collect(Collectors.groupingBy(Act::getDay, Collectors.summingDouble(Act::getFee)));
        Map<Genre, Long> actsPerGenre = all.stream()
                .collect(Collectors.groupingBy(Act::getGenre, Collectors.counting()));
        return new LineupStats(all.size(), totalFee, longestSet, feePerDay, actsPerGenre);
    }
}
