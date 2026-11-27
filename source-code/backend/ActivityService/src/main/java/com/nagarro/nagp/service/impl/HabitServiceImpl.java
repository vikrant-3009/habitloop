package com.nagarro.nagp.service.impl;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.CreateHabitRequest;
import com.nagarro.nagp.dto.HabitResponse;
import com.nagarro.nagp.entity.Habit;
import com.nagarro.nagp.repository.HabitRepository;
import com.nagarro.nagp.service.HabitService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HabitServiceImpl implements HabitService {

    private final HabitRepository habitRepository;

    public HabitServiceImpl(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    @Transactional
    public HabitResponse createHabit(CreateHabitRequest request, UserPrincipal principal) {
        Habit habit = Habit.builder()
                .tenantId(principal.tenantId())
                .userId(principal.userId())
                .name(request.name().trim())
                .description(request.description())
                .frequency(request.frequency())
                .target(request.target())
                .unit(request.unit().trim())
                .status("ACTIVE")
                .build();
        Habit savedHabit = habitRepository.save(habit);
        return toResponse(savedHabit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HabitResponse> getMyHabits(UserPrincipal principal) {
        return habitRepository
                .findAllByTenantIdAndUserIdOrderByCreatedAtDesc(
                        principal.tenantId(),
                        principal.userId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private HabitResponse toResponse(Habit habit) {
        return new HabitResponse(
                habit.getHabitId(),
                habit.getName(),
                habit.getDescription(),
                habit.getFrequency(),
                habit.getTarget(),
                habit.getUnit(),
                habit.getStatus(),
                habit.getCreatedAt()
        );
    }
}
