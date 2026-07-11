package com.pavitra.parkingapi.config;

import com.pavitra.parkingapi.entity.*;
import com.pavitra.parkingapi.repository.ParkingLotRepository;
import com.pavitra.parkingapi.repository.SlotRepository;
import com.pavitra.parkingapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once on application startup. Purely a convenience for local testing —
 * so you have an admin account and a sample lot/slots to hit immediately
 * without manually inserting rows. Safe to delete before "production" use.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ParkingLotRepository lotRepository;
    private final SlotRepository slotRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@parking.com").isEmpty()) {
            User admin = User.builder()
                    .name("Admin")
                    .email("admin@parking.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            System.out.println("Seeded admin account -> email: admin@parking.com | password: admin123");
        }

        if (lotRepository.count() == 0) {
            ParkingLot lot = ParkingLot.builder()
                    .name("KIET Campus Lot")
                    .location("Ghaziabad")
                    .build();
            lotRepository.save(lot);

            for (int i = 1; i <= 5; i++) {
                Slot slot = Slot.builder()
                        .slotNumber("A" + i)
                        .vehicleType(i % 2 == 0 ? Slot.VehicleType.TWO_WHEELER : Slot.VehicleType.FOUR_WHEELER)
                        .parkingLot(lot)
                        .build();
                slotRepository.save(slot);
            }
            System.out.println("Seeded sample parking lot with 5 slots (ids will show in H2 console)");
        }
    }
}
