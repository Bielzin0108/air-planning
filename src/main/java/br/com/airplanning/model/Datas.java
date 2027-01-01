package br.com.airplanning.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Datas {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private Datas() {
    }

    public static String formatar(LocalDateTime data) {
        return data == null ? "" : data.format(DATA_HORA);
    }
}
