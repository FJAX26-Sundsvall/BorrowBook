package se.chasacademy.fjax26.sundsvall.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/// Keeps the registered [BookingEventListener]s and hands every [BookingEvent]
/// to each of them in the order they were added.
///
/// Listeners are kept in a `CopyOnWriteArrayList`, so a listener may add or
/// remove listeners (including itself) while an event is being delivered
/// without disturbing the delivery in progress.
///
/// A listener that throws does not interrupt the booking operation that sent
/// the event, nor the listeners after it: the failure is reported on
/// `System.err` and delivery continues. See [#notifyListeners(BookingEvent)].
public class BookingEventPublisher {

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

    /// Delivers the event to every registered listener, in registration order.
    ///
    /// Each listener is called inside its own protected block. If a listener
    /// throws a `RuntimeException`, the listener's class, the event type, the
    /// booking id and the exception are written to `System.err` together with
    /// the stack trace, and the remaining listeners are still called. The
    /// failing listener stays registered and receives later events.
    ///
    /// `Error`s are not caught and propagate to the caller.
    ///
    /// @param event the event to deliver; never null
    public void notifyListeners(BookingEvent event) {
        for (BookingEventListener listener : listeners) {
            try {
                listener.onBookingEvent(event);
            } catch (RuntimeException e) {
                System.err.println("Booking event listener " + listener.getClass().getName()
                        + " failed on " + event.type() + " event for booking " + event.bookingId() + ": " + e);
                e.printStackTrace();
            }
        }
    }

}
