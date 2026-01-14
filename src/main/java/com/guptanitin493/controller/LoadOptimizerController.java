package com.guptanitin493.controller;

import com.guptanitin493.exception.PayloadTooLargeException;
import com.guptanitin493.model.LoadOptimizerResponse;
import com.guptanitin493.model.LoadOptimizerRequest;
import com.guptanitin493.service.LoadOptimizerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/load-optimizer")
@RequiredArgsConstructor
public class LoadOptimizerController {

    private final LoadOptimizerService loadOptimizerService;

    @PostMapping("/optimize")
    public ResponseEntity<LoadOptimizerResponse> optimizeLoad(@RequestBody LoadOptimizerRequest request) {
//        System.out.println(request);

        if (request.getOrders().size() > 22)
            throw new PayloadTooLargeException("Orders size exceeds maximum allowed limit");

        LoadOptimizerResponse response = loadOptimizerService.optimize(request);
        return ResponseEntity.ok(response);
    }

}
