package br.edu.utfpr.coffeecandy.distribuicao.util;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Utilitário para conversão e exibição de datas.
 *
 * <p>No sistema, as datas são sempre representadas por {@link LocalDate}.
 * Esta classe faz a ponte com o componente {@code JDateChooser} (JCalendar),
 * que trabalha com {@link java.util.Date}, e formata datas apenas para exibição.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class ConversorData {

    /** Formato brasileiro usado em telas e tabelas. */
    public static final DateTimeFormatter FORMATO_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Classe utilitária: não deve ser instanciada. */
    private ConversorData() {
    }

    /**
     * Converte um {@link Date} (vindo do JDateChooser) em {@link LocalDate}.
     *
     * @param data data a converter
     * @return data equivalente, ou {@code null} se a data for {@code null}
     */
    public static LocalDate paraLocalDate(Date data) {
        if (data == null) {
            return null;
        }
        return data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Converte um {@link LocalDate} em {@link Date}, para preencher um JDateChooser.
     *
     * @param data data a converter
     * @return data equivalente (meia-noite no fuso local), ou {@code null}
     */
    public static Date paraDate(LocalDate data) {
        if (data == null) {
            return null;
        }
        return Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Formata uma data para exibição (dd/MM/aaaa).
     *
     * @param data data a formatar
     * @return data formatada, ou string vazia se {@code null}
     */
    public static String formatar(LocalDate data) {
        return data == null ? "" : FORMATO_BR.format(data);
    }
}
