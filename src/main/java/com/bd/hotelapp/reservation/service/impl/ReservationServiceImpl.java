package com.bd.hotelapp.reservation.service.impl;

import com.bd.hotelapp.guest.domain.entity.Guest;
import com.bd.hotelapp.guest.service.GuestService;
import com.bd.hotelapp.guest.util.EmailNormalizer;
import com.bd.hotelapp.reservation.domain.command.CreateMyReservationCommand;
import com.bd.hotelapp.reservation.domain.command.CreateReservationCommand;
import com.bd.hotelapp.reservation.domain.command.ReservationLookupCommand;
import com.bd.hotelapp.reservation.domain.entity.Reservation;
import com.bd.hotelapp.reservation.domain.entity.ReservationStatus;
import com.bd.hotelapp.reservation.exception.*;
import com.bd.hotelapp.reservation.repository.ReservationRepository;
import com.bd.hotelapp.reservation.service.ReservationService;
import com.bd.hotelapp.room.domain.entity.Room;
import com.bd.hotelapp.room.service.RoomService;
import com.bd.hotelapp.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class ReservationServiceImpl implements ReservationService {

    private static final int MAX_NIGHTS = 30;

    private final RoomService roomService;
    private final ReservationRepository reservationRepository;
    private final Clock clock;
    private final GuestService guestService;
    private final UserService userService;

    public ReservationServiceImpl(RoomService roomService, ReservationRepository reservationRepository, Clock clock, GuestService guestService, UserService userService) {
        this.roomService = roomService;
        this.reservationRepository = reservationRepository;
        this.clock = clock;
        this.guestService = guestService;
        this.userService = userService;
    }
    
    // create

    @Override
    @Transactional
    public Reservation createReservation(CreateReservationCommand createReservationCommand) {
        return placeReservation(
                () -> guestService.findOrCreate(
                        createReservationCommand.guestFirstName(),
                        createReservationCommand.guestLastName(),
                        createReservationCommand.guestEmail()
                ),
                createReservationCommand.roomId(),
                createReservationCommand.checkIn(),
                createReservationCommand.checkOut(),
                createReservationCommand.guestCount()
        );
    }

    @Override
    @Transactional
    public Reservation createMyReservation(CreateMyReservationCommand createMyReservationCommand) {
        return placeReservation(
                () -> guestService.getGuest(userService.getGuestId(createMyReservationCommand.userId())),
                createMyReservationCommand.roomId(),
                createMyReservationCommand.checkIn(),
                createMyReservationCommand.checkOut(),
                createMyReservationCommand.guestCount()
        );
    }

    // read

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation getReservation(UUID id) {
        return reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException(id));
    }

    @Override
    public Reservation lookupReservation(ReservationLookupCommand reservationLookupCommand) {
        String email = EmailNormalizer.normalize(reservationLookupCommand.email());
        UUID reservationId = reservationLookupCommand.reservationId();

        Reservation reservation = getReservation(reservationId);

        if (!reservation.getGuest().getEmail().equals(email)) {
            throw new ReservationNotFoundException(reservationId);
        }

        return reservation;
    }

    @Override
    public List<Reservation> getMyReservations(UUID userId) {
        UUID guestId = userService.getGuestId(userId);
        return reservationRepository.findByGuestId(guestId);
    }

    @Override
    public Reservation getMyReservation(UUID userId, UUID reservationId) {
        UUID guestId = userService.getGuestId(userId);

        Reservation reservation = getReservation(reservationId);

        if (!guestId.equals(reservation.getGuest().getId())) {
            throw new ReservationNotFoundException(reservationId);
        }

        return reservation;
    }

    // cancel

    @Override
    @Transactional
    public Reservation cancelReservation(UUID id) {
        Reservation reservation = getReservation(id);

        validateNotCancelled(reservation);
        validateBeforeCheckOut(reservation);

        reservation.cancel();

        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation cancelMyReservation(UUID userId, UUID reservationId) {
        Reservation reservation = getMyReservation(userId, reservationId);

        validateNotCancelled(reservation);
        validateBeforeCheckIn(reservation);

        reservation.cancel();

        return reservationRepository.save(reservation);
    }

    // private – creation

    private Reservation placeReservation(Supplier<Guest> guestResolver, UUID roomId, LocalDate checkIn, LocalDate checkOut, Integer guestCount) {
        validateStayDate(checkIn, checkOut);

        Room room = roomService.getRoom(roomId);

        validateCapacity(guestCount, room);
        validateRoomAvailability(checkIn, checkOut, room);

        BigDecimal totalPrice = getTotalPrice(checkIn, checkOut, room.getRoomType().getPricePerNight());

        // resolved only after all validations pass, so a rejected request never creates a guest
        Guest guest = guestResolver.get();

        Reservation reservation = new Reservation(
                room,
                guest,
                checkIn,
                checkOut,
                guestCount,
                totalPrice,
                Instant.now(clock)
        );

        return reservationRepository.save(reservation);
    }

    private void validateStayDate(LocalDate checkIn, LocalDate checkOut) {
        LocalDate today = LocalDate.now(clock);

        if (checkIn.isBefore(today)) {
            throw new InvalidStayDateException("Check in date cannot be before today");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidStayDateException("Check out date must be after check in date");
        }

        if (getStayNightsCount(checkIn, checkOut) > MAX_NIGHTS) {
            throw new InvalidStayDateException("Stay length cannot be longer than %s nights".formatted(MAX_NIGHTS));
        }
    }

    private void validateCapacity(Integer guestCount, Room room) {
        int capacity = room.getRoomType().getCapacity();

        if (guestCount > capacity) {
            throw new GuestCountExceedsCapacityException(guestCount, capacity);
        }
    }

    private void validateRoomAvailability(LocalDate checkIn, LocalDate checkOut, Room room) {
        if (reservationRepository.existsOverlapping(room.getId(), checkIn, checkOut)) {
            throw new RoomNotAvailableException("Room %s is not available in %s - %s".formatted(room.getNumber(), checkIn, checkOut));
        }
    }

    private BigDecimal getTotalPrice(LocalDate checkIn, LocalDate checkOut, BigDecimal pricePerNight) {
        long nights = getStayNightsCount(checkIn, checkOut);
        return pricePerNight.multiply(BigDecimal.valueOf(nights));
    }

    private long getStayNightsCount(LocalDate checkIn, LocalDate checkOut) {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    // private – cancellation

    private void validateNotCancelled(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ReservationAlreadyCancelledException(reservation.getId());
        }
    }

    // guests can cancel only before the stay starts
    private void validateBeforeCheckIn(Reservation reservation) {
        if (!LocalDate.now(clock).isBefore(reservation.getCheckIn())) {
            throw new TooLateForReservationCancelException(reservation.getId(), "check-in");
        }
    }

    // staff can cancel also during the stay, but not once it has ended (check-out day included)
    private void validateBeforeCheckOut(Reservation reservation) {
        if (!LocalDate.now(clock).isBefore(reservation.getCheckOut())) {
            throw new TooLateForReservationCancelException(reservation.getId(), "check-out");
        }
    }
}
