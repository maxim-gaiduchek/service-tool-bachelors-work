package ust.servicetool.common.services.utils;

import lombok.experimental.UtilityClass;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@UtilityClass
public class DateTimeUtils {

    public final String DEFAULT_TIME_ZONE = "UTC";
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public ZonedDateTime convertDateStartDay(String date) {
        var localDate = LocalDate.parse(date, DATE_FORMATTER);
        return convertDateStartDay(localDate);
    }

    public ZonedDateTime convertDateStartDay(LocalDate localDate) {
        return localDate.atStartOfDay(ZoneId.of(DEFAULT_TIME_ZONE));
    }

    public ZonedDateTime convertDateEndDay(String date) {
        var localDate = LocalDate.parse(date, DATE_FORMATTER);
        return convertDateEndDay(localDate);
    }

    public ZonedDateTime convertDateEndDay(LocalDate localDate) {
        return convertDateStartDay(localDate)
                .plusDays(1)
                .minusNanos(1);
    }

    public LocalDate convertToLocalDate(String date) {
        if (Objects.isNull(date) || date.isBlank()) {
            return null;
        }
        return LocalDate.parse(date, DATE_FORMATTER);
    }

    public LocalDateTime convertToLocalStartDay(String date) {
        if (Objects.isNull(date) || date.isBlank()) {
            return null;
        }
        var localDate = convertToLocalDate(date);
        return localDate.atStartOfDay();
    }

    public LocalDateTime convertToLocalEndDay(String date) {
        if (Objects.isNull(date) || date.isBlank()) {
            return null;
        }
        var localDate = convertToLocalDate(date);
        return localDate.atTime(23, 59, 59);
    }

    public LocalTime convertToLocalTime(String time) {
        return LocalTime.parse(time, TIME_FORMATTER);
    }

    public LocalDate fetchDateYearsAgo(int years) {
        return LocalDate.now().minusYears(years);
    }

    public boolean isBeforeOrEqual(LocalDate first, LocalDate second) {
        return first.isBefore(second) || first.isEqual(second);
    }

    public boolean isBeforeOrEqual(ZonedDateTime first, ZonedDateTime second) {
        return first.isBefore(second) || first.isEqual(second);
    }

    public boolean isInPast(LocalDate date) {
        return date.isBefore(LocalDate.now());
    }

    public boolean isInPast(ZonedDateTime dateTime) {
        return dateTime.isBefore(ZonedDateTime.now());
    }

    public boolean isInFuture(LocalDate date) {
        return LocalDate.now().isBefore(date);
    }

    public boolean isInFuture(ZonedDateTime dateTime) {
        return ZonedDateTime.now().isBefore(dateTime);
    }

    public boolean isBetween(LocalDate lessonDate, LocalDate startDate, LocalDate endDate) {
        return isBeforeOrEqual(startDate, lessonDate) && (endDate == null || isBeforeOrEqual(lessonDate, endDate));
    }

    public boolean hasOverlapDate(LocalDate firstStart, LocalDate firstEnd, LocalDate secondStart, LocalDate secondEnd) {
        return firstStart.isBefore(secondEnd) // TODO fix (add ==)
               && secondStart.isBefore(firstEnd);
    }

    public boolean hasOverlapTime(LocalTime firstStart, LocalTime firstEnd, LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd)
               && secondStart.isBefore(firstEnd);
    }

    public LocalDate convertToZonedLocalDate(ZonedDateTime zonedDateTime, ZoneId timeZone) {
        if (Objects.isNull(zonedDateTime)) {
            return null;
        }
        return zonedDateTime.withZoneSameInstant(timeZone).toLocalDate();
    }

    public ZonedDateTime convertToZonedStartDay(LocalDate localDate, ZoneId timeZone) {
        if (Objects.isNull(localDate)) {
            return null;
        }
        return localDate.atStartOfDay(timeZone).withZoneSameInstant(timeZone);
    }

    public ZonedDateTime convertToZonedStartDay(String date, ZoneId timeZone) {
        var localDate = LocalDate.parse(date, DATE_FORMATTER);
        return convertToZonedStartDay(localDate, timeZone);
    }

    public ZonedDateTime convertToZonedEndDay(LocalDate localDate, ZoneId timeZone) {
        if (Objects.isNull(localDate)) {
            return null;
        }
        return localDate.atStartOfDay(timeZone)
                .withZoneSameInstant(timeZone)
                .plusDays(1)
                .minusMinutes(1);
    }

    public ZonedDateTime convertToZonedEndDay(String date, ZoneId timeZone) {
        var localDate = LocalDate.parse(date, DATE_FORMATTER);
        return convertToZonedEndDay(localDate, timeZone);
    }

    public LocalTime convertToZonedLocalTime(ZonedDateTime zonedDateTime, ZoneId userZone) {
        if (Objects.isNull(zonedDateTime)) {
            return null;
        }
        return zonedDateTime.withZoneSameInstant(userZone).toLocalTime();
    }

    public static LocalDateTime convertUserLocalDateStartToUtc(String date, ZoneId userZone) {
        if (Objects.isNull(date)) {
            return null;
        }
        var localDate = convertToLocalDate(date);
        return localDate.atStartOfDay(userZone)
                .withZoneSameInstant(ZoneId.of(DEFAULT_TIME_ZONE))
                .toLocalDateTime();
    }

    public static LocalDateTime convertUserLocalDateEndToUtc(String date, ZoneId userZone) {
        if (Objects.isNull(date)) {
            return null;
        }
        var localDate = convertToLocalDate(date);
        return localDate.atTime(LocalTime.MAX)
                .atZone(userZone)
                .withZoneSameInstant(ZoneId.of(DEFAULT_TIME_ZONE))
                .toLocalDateTime();
    }
}
