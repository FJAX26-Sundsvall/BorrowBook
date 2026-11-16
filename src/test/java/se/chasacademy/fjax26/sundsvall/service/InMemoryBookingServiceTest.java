package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

public class InMemoryBookingServiceTest extends AbstractBookingServiceTest {

    @Override
    protected BookingRepository createBookingRepository() {
        return new InMemoryBookingRepository();
    }

    @Override
    protected EquipmentRepository createEquipmentRepository() {
        return new InMemoryEquipmentRepository();
    }
}
