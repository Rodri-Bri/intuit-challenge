package com.clinica.helpers;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DateTimeUtils {

    static final int ABSENCE_WINDOW_HOURS = 24;

    public static boolean isWithinCancellationWindow(LocalDateTime fechaTurno) {
        long horasDesdeElTurno = ChronoUnit.HOURS.between(fechaTurno, LocalDateTime.now());
        return horasDesdeElTurno >= 0 && horasDesdeElTurno <= ABSENCE_WINDOW_HOURS;
    }
}
