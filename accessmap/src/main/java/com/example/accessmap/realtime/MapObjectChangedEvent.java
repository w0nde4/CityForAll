package com.example.accessmap.realtime;

/**
 * Событие изменения объекта на карте. Уходит клиентам по SSE после коммита
 * транзакции (см. {@link MapObjectEventsListener}).
 *
 * @param type   ramp | road | crossing
 * @param action created | updated | deleted
 * @param id     идентификатор объекта
 */
public record MapObjectChangedEvent(String type, String action, Long id) {
}
