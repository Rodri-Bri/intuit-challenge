package com.clinica.helpers;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DateTimeUtils {

    public static boolean isWithinCancellationWindow(LocalDateTime fechaTurno) {
        long horasDesdeElTurno = ChronoUnit.HOURS.between(fechaTurno, LocalDateTime.now());
        return horasDesdeElTurno >= 0 && horasDesdeElTurno <= 24;
    }
}
