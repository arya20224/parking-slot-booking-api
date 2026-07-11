package com.pavitra.parkingapi.controller;

import com.pavitra.parkingapi.dto.LotDtos.*;
import com.pavitra.parkingapi.service.LotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lots")
@RequiredArgsConstructor
public class LotController {

    private final LotService lotService;

    @GetMapping
    public ResponseEntity<List<LotResponse>> getAllLots() {
        return ResponseEntity.ok(lotService.getAllLots());
    }

    @GetMapping("/{id}/slots")
    public ResponseEntity<List<SlotResponse>> getSlots(@PathVariable Long id) {
        return ResponseEntity.ok(lotService.getSlotsForLot(id));
    }
}
