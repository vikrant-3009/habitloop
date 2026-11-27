package com.nagarro.nagp.service;

import com.nagarro.nagp.config.UserPrincipal;
import com.nagarro.nagp.dto.CreateHabitRequest;
import com.nagarro.nagp.dto.HabitResponse;

import java.util.List;

public interface HabitService {

    HabitResponse createHabit(CreateHabitRequest request, UserPrincipal principal);

    List<HabitResponse> getMyHabits(UserPrincipal principal);
}
