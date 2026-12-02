package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingLimitExceededException;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentUnavailableException;
import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.json.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

public class Main {

    static void main(String[] args) {

        try {
            EquipmentRepository equipmentRepository;
            BookingRepository bookingRepository;
            CategoryRepository categoryRepository;
            UserRepository userRepository;
            ActivityRepository activityRepository;

//            if (args.length > 0 && args[0].equals("JSON")) {
                IO.println("\nUsing JSON repositories...\n");
                equipmentRepository = new JsonEquipmentRepository(Path.of("data", "equipment.json"));
                bookingRepository = new JsonBookingRepository(Path.of("data", "bookings.json"));
                categoryRepository = new JsonCategoryRepository(Path.of("data", "categories.json"));
                userRepository = new JsonUserRepository(Path.of("data", "users.json"));
                activityRepository = new JsonActivityRepository(Path.of("data", "activity_log.json"));
//            } else {
//                IO.println("\nUsing InMemory repositories...\n");
//                equipmentRepository = new InMemoryEquipmentRepository();
//                categoryRepository = new InMemoryCategoryRepository();
//                bookingRepository = new InMemoryBookingRepository();
//                userRepository = new InMemoryUserRepository();
//                activityRepository = new InMemoryActivityRepository();
//            }

            ActivityService activityService = new ActivityService(activityRepository);
            CategoryService categoryService = new CategoryService(categoryRepository, activityService);
            BookingEventPublisher bookingEventPublisher = new BookingEventPublisher();
            EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, activityService);
            UserService userService = new UserService(userRepository, equipmentService, activityService);
            BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher);
            EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingService, equipmentService);


            DemoItems demoItems = new DemoItems(equipmentService, categoryService, userService, bookingService);
            demoItems.demoItems();
            User admin = new User(UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN);
            User leader = userService.createUser(admin, "Leader", "leader@example.com", UserRole.LEADER);
            User member = userService.createUser(admin, "Member", "member@example.com", UserRole.MEMBER);
            User member2 = userService.createUser(admin, "Membe2", "member2@example.com", UserRole.MEMBER);


            // STORIES: M1, A4, L1
            /*
                Viktor: M1.1 - 1.3, L1.1-1.2
                Hallis: M1.4 - 1.6, ev. test coverage
                Snyggis: L1.3 - 1.6
                Ahmet: A4.1 & A4.4
                André: A4.2 - 4.5


            */

            IO.println("""
                    Story M1: Som en medlem vill jag kunna se vilka resurser som går att låna...
                        Feature M1.1 – Söka resurser (Task M1.1.1, Task M1.1.2, Task M1.1.3)
                        Feature M1.2 – Förbättrad sökning (Task M1.2.1, Task M1.2.2, Task M1.2.3)
                        Feature M1.3 – Kombinerad filtrering (Task M1.3.1, Task M1.3.2, Task M1.3.3)
                        Feature M1.5 – Flexibel sortering av resurser (v.3) (Task M1.5.1, Task M1.5.2, Task M1.5.3)
                        Feature M1.6 – Funktionell filtrering och sökmotor (v.3) (Task M1.6.1, Task M1.6.2)
                    """);

            // Viktor

            IO.println("\nFind equipment by name, term: `Foot`");
            IO.readln("Enter to continue..\n");

            List<Equipment> equipmentByName = equipmentService.getEquipmentByName("Foot");
            equipmentByName.forEach(IO::println);

            IO.println("\nFind equipment by name and category, term: `Yamaha` and `MUSIc_InStrument` (case insensitive)");
            IO.readln("Enter to continue..\n");

            List<Equipment> equipmentByNameAndCategory = equipmentService.searchEquipmentByNameAndCategory("Yamaha", "MUSIc_InStrument");
            equipmentByNameAndCategory.forEach(IO::println);

            IO.println("""
                    
                    Combined filter search with predicates: Category filter and manufacturer filter (partial terms)
                    Terms: "VEHICL", "Vol"
                    """);
            IO.readln("Enter to continue..\n");

            List<Equipment> searchByPredicate = equipmentService.searchEquipment(EquipmentPredicates.categoryFilter("VEHICL").and(EquipmentPredicates.manufacturerContains("Vol")));
            searchByPredicate.forEach(IO::println);

            // Hallis
            List<Equipment> allEquipment = equipmentService.getAll();
            IO.println("\nSort by Category: ");
            IO.readln("Enter to continue..\n");

            allEquipment = allEquipment.stream()
                    .sorted(EquipmentComparators.BY_CATEGORY)
                    .toList();
            allEquipment.forEach(e -> IO.println("-> " + e));

            IO.println("\nSort by Manufacturer (Unknown last)");
            IO.readln("Enter to continue..\n");

            allEquipment = allEquipment.stream()
                    .sorted(EquipmentComparators.BY_MANUFACTURER_UNKNOWN_LAST)
                    .toList();
            allEquipment.forEach(e -> IO.println("-> " + e));

            IO.println("\nFeature M1.4 – Favoriter (Task M1.4.1, Task M1.4.2, Task M1.4.3");
            IO.readln("Enter to continue..\n");

            equipmentService.getEquipmentByCategory("MUSIC_INSTRUMENT").forEach(e -> userService.addEquipmentUUIDToFavorite(e.id(), admin));
            List<Equipment> adminsFavorites = userService.getUserFavorites(admin);
            IO.println("Admins favorite items: \n");
            adminsFavorites.forEach(IO::println);

            IO.println("\nRemoving Gibson Guitar from favorites:\n");
            IO.readln("Enter to continue..\n");
            userService.removeEquipmentFavorite(equipmentService.getEquipmentByName("Gibson").getFirst().id(), admin);
            adminsFavorites = userService.getUserFavorites(admin);
            adminsFavorites.forEach(IO::println);

            IO.readln("Enter to continue to next Story..\n");

            IO.println("""
            Story A4: Som administratör vill jag kunna styra bokningsregler...
            
            Feature A4.1 – Begränsa antal aktiva bokningar (Task A4.1.1, Task A4.1.2, Task A4.1.3)
            Feature A4.4 – Funktionell regelvalidering för bokningar (v.3) (Task A4.4.1, Task A4.4.2)""");

            // Ahmet
            Equipment baseball = equipmentService.getEquipmentByName("Baseball").getFirst();
            Equipment football = equipmentService.getEquipmentByName("Football").getFirst();
            Equipment mazda = equipmentService.getEquipmentByName("Mazda").getFirst();
            Equipment volvo = equipmentService.getEquipmentByName("Volvo").getFirst();
            Booking baseballBooking = bookingService.createBooking(admin, List.of(baseball), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            Booking footballBooking = bookingService.createBooking(admin, List.of(football), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            bookingService.createBooking(admin, List.of(mazda), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));

            IO.println("\nCreate booking for Volvo, should fail due to booking limit, member has "
                    + bookingRepository.countActiveBookingsByCustomerId(member.getId()) +" bookings and max is "
            + member.role().getMaxActiveBookings() + " bookings");
            IO.readln("Enter to continue..\n");

            try {
                bookingService.createBooking(admin, List.of(volvo), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            } catch (BookingLimitExceededException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + e.getMessage());
            }

            IO.println("""
                
                Feature A4.2 – Förhindra dubbelbokningar (Task A4.2.1, Task A4.2.2, Task A4.2.3)
                Feature A4.3 – Hantera resurser som inte är tillgängliga (A4.3.1, Task A4.3.2, Task A4.3.3)
                Feature A4.4 – Funktionell regelvalidering för bokningar (v.3) (Task A4.4.1, Task A4.4.2)""");
            IO.readln("Enter to continue..\n");

            // André
            mazda = equipmentService.getEquipmentById(mazda.id());
            IO.println("Equipment status: " + mazda.status() + " | ID: " + mazda.id());
            IO.println("\nCreate booking for Mazda, should fail due to equipment status: " + mazda.status());
            try {
                bookingService.createBooking(admin, List.of(mazda), leader, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            } catch (EquipmentUnavailableException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + e.getMessage());
            }



            IO.println("\nFeature A4.5 – Anpassad domänfelhantering och valideringsinfrastruktur (v.4) (Task A4.5.1, Task A4.5.2");

            IO.readln("Enter to continue..\n");

            IO.println("\nCreate booking as member, should fail due to role: " + member.role());
            try {
                bookingService.createBooking(member, List.of(volvo), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            } catch (UnauthorizedAccessException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + "Unauthorized attempt at creating booking.");
            }

            IO.readln("Enter to continue..\n");

            IO.println("\nCanceling booking as not 'owner' should fail");
            try {
                bookingService.cancelBooking(member2, baseballBooking.id());
            } catch (UnauthorizedAccessException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + "Unauthorized attempt at canceling booking.");
            }

            IO.readln("Enter to continue..\n");

            IO.println("\nCreating user as member should fail because of role: " + member.role() + " not authorized");
            try {
                userService.createUser(member, "Member2", "member2@example.com", UserRole.MEMBER);
            } catch (UnauthorizedAccessException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + "Unauthorized attempt at creating user.");
            }

            IO.readln("Enter to continue..\n");

            IO.println("\nMarking equipment as booked as member should fail because of role: " + member.role() + " not authorized");
            try {
                equipmentService.markAsBooked(member, mazda.id());
            } catch (UnauthorizedAccessException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + "Unauthorized attempt at changing status on equipment.");
            }

            IO.readln("Enter to continue to next Story..\n");

            IO.println("""
                    
                    Story L1: Som en ledare vill jag kunna se vilka resurser som finns tillgängliga...
                    Feature L1.1 – Översikt över resurser (Task L1.1.1, Task L1.1.2, Task L1.1.3)
                    Feature L1.2 – Förbättrad resursöversikt (Task L1.2.1, Task L1.2.2, Task L1.2.3)""");
            IO.readln("Enter to continue..\n");

            List<Equipment> availableEquipment = equipmentService.getAvailableEquipment(leader);
            availableEquipment.forEach(IO::println);

            IO.println("\nFootball is booked and not shown above:\n " + equipmentService.getEquipmentByName("Football").getFirst());

            IO.readln("Enter to continue..\n");

            IO.println("\nTrying to list available equipment as member should fail because of role");
            IO.readln("Enter to continue..\n");

            IO.println("\n" + member.role() + " not authorized");
            try {
                equipmentService.getAvailableEquipment(member);
            } catch (UnauthorizedAccessException e) {
                IO.println(e.getClass().getSimpleName()+ ": " + "Unauthorized attempt at listing available equipment");
            }

            IO.readln("Enter to continue..\n");

            IO.println("""
                    
                    Feature L1.3 – Mest använda resurser (Task L1.3.1, Task L1.3.2, Task L1.3.3)
                    Feature L1.4 – Streams-baserad statistik och nyttjanderapportering (v.4) (Task L1.4.1, Task L1.4.2, Task L1.4.3)""");
            IO.readln("Enter to continue..\n");

            // Snyggis
            baseballBooking = bookingService.setBookingStatusBorrowed(admin, baseballBooking);
            bookingService.setBookingStatusBorrowed(admin, footballBooking);

            bookingService.returnBooking(admin, baseballBooking.id());
            baseballBooking = bookingService.createBooking(admin, List.of(baseball), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));
            bookingService.setBookingStatusBorrowed(admin, baseballBooking);

            IO.println("\nMost used equipment: ");
            String mostUsedEquipment = statisticsService.getFormattedMostUsedEquipment(equipmentService.getAll(), 3);
            IO.println(mostUsedEquipment);

            IO.readln("Enter to continue..\n");

            ReportExportService exportService = new ReportExportService(statisticsService, equipmentService);

            IO.println("\nFeature L1.6 – Expansionsfeature: Interaktiv Exporthantering & CSV-rapporter (v.5) (Task L1.6.1)");
            IO.readln("Enter to continue..\n");
            Path reportPath = Path.of("story-demo");
            Path reportCSVFile = reportPath.resolve("report.csv");
            Path reportTXTFile = reportPath.resolve("report.txt");
            try {
                if (Files.exists(reportPath)) {
                    IO.println("Deleting existing report files");
                    Files.delete(reportCSVFile);
                    Files.delete(reportTXTFile);
                } else {
                    Files.createDirectory(reportPath);
                }
            } catch (IOException e) {
                IO.println("Failed to create directory");
            }

            IO.print("\nCreating report files:");
            exportService.exportReport(reportCSVFile, ExportFormat.CSV);
            List<String> readCSV = new ArrayList<>();
            try {
                readCSV = Files.readAllLines(reportCSVFile);
            } catch (IOException e) {
                IO.println("Failed to read file");
            }

            exportService.exportReport(reportTXTFile, ExportFormat.TXT);
            List<String> readTXT = new ArrayList<>();
            try {
                readTXT = Files.readAllLines(reportTXTFile);
            } catch (IOException e) {
                IO.println("Failed to read file");
            }

            IO.println("====== [CSV REPORT] ======");
            readCSV.forEach(IO::println);

            IO.readln("Enter to continue..\n");

            IO.println("\n====== [TXT REPORT] ======");
            readTXT.forEach(IO::println);

            IO.readln("Enter to continue..\n");


        } catch (StorageException e) {
            IO.println("STORAGE ERROR: " + e.getMessage());
        }
    }
}
