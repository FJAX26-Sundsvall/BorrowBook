package se.chasacademy.fjax26.sundsvall.event;

import java.util.EventListener;

/// Callback for [BookingEvent]s. Register with `BookingService.addListener`; being a functional interface,
/// a lambda such as `event -> IO.println(event)` is enough.
///
/// Listeners are invoked synchronously on the thread that triggered the event, so they should return quickly
/// and must not throw, or the originating booking operation fails after its state has already been saved.
@FunctionalInterface
public interface BookingEventListener extends EventListener {

    /// Called once per emitted event.
    ///
    /// @param event The event; never null.
    void onBookingEvent(BookingEvent event);

}
