package se.chasacademy.fjax26.sundsvall.event;

import java.util.EventListener;

@FunctionalInterface
public interface BookingEventListener extends EventListener {

    void onBookingEvent(BookingEvent event);

}
