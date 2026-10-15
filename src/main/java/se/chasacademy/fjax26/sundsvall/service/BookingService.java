package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;

import java.time.LocalDateTime;

public class BookingService {

    BookingRepository repository = new InMemoryBookingRepository();

    public void createBooking(Equipment equipment, User user, LocalDateTime bookingDate) {
        Booking booking = new Booking(repository.generateRandomId(), equipment.getId(), user.getId(), bookingDate);
    }

    public void cancelBooking(Booking booking) {
        booking.setStatus(BookingStatus.CANCELED);
    }

    public void returnBooking(Booking booking) {
        booking.setStatus(BookingStatus.RETURNED);
    }

}
