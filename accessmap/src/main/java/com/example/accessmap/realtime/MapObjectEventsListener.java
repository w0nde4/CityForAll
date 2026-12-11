package com.example.accessmap.realtime;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Рассылает событие клиентам ТОЛЬКО после успешного коммита: если транзакция
 * откатилась, клиенты не узнают о несуществующем изменении.
 */
@Component
public class MapObjectEventsListener {

    private final MapObjectEventBroadcaster broadcaster;

    public MapObjectEventsListener(MapObjectEventBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onChanged(MapObjectChangedEvent event) {
        broadcaster.broadcast(event);
    }
}
