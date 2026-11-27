package com.nagarro.nagp.controller;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.CreateHabitRequest;
import com.nagarro.nagp.dto.HabitResponse;
import com.nagarro.nagp.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HabitResponse createHabit(
            @Valid @RequestBody CreateHabitRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return habitService.createHabit(request, principal);
    }

    @GetMapping
    public List<HabitResponse> getMyHabits(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return habitService.getMyHabits(principal);
    }
}
