package se.chasacademy.fjax26.sundsvall.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class BookingEventPublisher {

    public BookingEventPublisher() {}

    private final List<BookingEventListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(BookingEventListener listener) {
        if (listener != null) {
            listeners.removeIf(i -> i == listener);
        }
    }

    public void notifyListeners(BookingEvent event) {
        for (BookingEventListener listener : listeners) {
            listener.onBookingEvent(event);
        }
    }

}
