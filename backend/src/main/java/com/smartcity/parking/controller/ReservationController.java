package com.smartcity.parking.controller;

import com.smartcity.parking.dto.ReservationDto;
import com.smartcity.parking.dto.ReservationRequest;
import com.smartcity.parking.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto create(@AuthenticationPrincipal UserDetails principal,
                                 @Valid @RequestBody ReservationRequest request) {
        return service.create(principal.getUsername(), request);
    }

    @GetMapping("/user/{userId}")
    public List<ReservationDto> getByUser(@PathVariable Long userId) {
        return service.findByUserId(userId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal,
                                       @PathVariable Long id) {
        service.delete(principal.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
