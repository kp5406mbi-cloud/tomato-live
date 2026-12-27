package com.tomato.controller;

import com.tomato.service.DispatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dispatch")
public class DispatchController {

    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/{orderId}/retry")
    public ResponseEntity<String> retryDispatch(
            @PathVariable Long orderId
    ) {
        dispatchService.dispatchOrder(orderId);

        return ResponseEntity.ok(
                "Dispatch retry triggered for order: " + orderId
        );
    }
}