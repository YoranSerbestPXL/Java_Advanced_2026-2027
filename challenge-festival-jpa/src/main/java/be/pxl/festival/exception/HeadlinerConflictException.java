package be.pxl.festival.exception;

import be.pxl.festival.model.FestivalDay;
import be.pxl.festival.model.Stage;

public class HeadlinerConflictException extends RuntimeException {

    public HeadlinerConflictException(FestivalDay day, Stage stage) {
        super("Er staat op " + day + " al een headliner op " + stage);
    }
}
