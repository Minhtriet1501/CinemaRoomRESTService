package com.cinema.controller;

import com.cinema.dto.PurchaseResponse;
import com.cinema.dto.TokenRequest;
import com.cinema.model.CinemaRoom;
import com.cinema.model.Seat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@RestController
public class CinemaController {
    private final CinemaRoom cinemaRoom;
    private final Map<UUID, Seat> tokenMap = new HashMap<>();

    public CinemaController() {
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            for (int j = 1; j <= 9; j++) {
                seats.add(new Seat(i, j));
            }
        }
        this.cinemaRoom = new CinemaRoom(9, 9, seats);
    }

    @GetMapping("/seats")
    public Map<String, Object> getSeats() {
        List<Seat> available = cinemaRoom.getSeats().stream()
                .filter(s -> !s.isPurchased())
                .collect(Collectors.toList());
        return Map.of(
                "rows", cinemaRoom.getRows(),
                "columns", cinemaRoom.getColumns(),
                "seats", available
        );
    }

    @PostMapping("/purchase")
    public PurchaseResponse purchase(@RequestBody Seat request) {
        int row = request.getRow();
        int column = request.getColumn();

        if (row < 1 || row > 9 || column < 1 || column > 9) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The number of a row or a column is out of bounds!");
        }

        Seat seat = cinemaRoom.getSeats().stream()
                .filter(s -> s.getRow() == row && s.getColumn() == column)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "The number of a row or a column is out of bounds!"));

        if (seat.isPurchased()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The ticket has been already purchased!");
        }

        seat.setPurchased(true);
        UUID token = UUID.randomUUID();
        tokenMap.put(token, seat);
        return new PurchaseResponse(token, seat);
    }

    @PostMapping("/return")
    public Map<String, Object> returnTicket(@RequestBody TokenRequest request) {
        UUID token = request.getToken();
        Seat seat = tokenMap.get(token);

        if (seat == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong token!");
        }

        seat.setPurchased(false);
        tokenMap.remove(token);
        return Map.of("ticket", seat);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats(@RequestParam(required = false) String password) {
        if (password == null || !password.equals("super_secret")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "The password is wrong!");
        }

        long purchased = cinemaRoom.getSeats().stream().filter(Seat::isPurchased).count();
        long available = 81 - purchased;
        long income = cinemaRoom.getSeats().stream()
                .filter(Seat::isPurchased)
                .mapToLong(Seat::getPrice)
                .sum();

        return Map.of("income", income, "available", available, "purchased", purchased);
    }
}
