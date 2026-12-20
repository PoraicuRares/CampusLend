package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.UpdateCampusRequest;
import com.campuslend.backend.dto.response.UserResponse;
import com.campuslend.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMyProfile(@RequestHeader("X-User-Id")UUID currentUserId){
        return userService.getMyProfile(currentUserId);
    }

    @PatchMapping("/me/campus")
    public UserResponse updateCampus(@RequestHeader("X-User-Id")UUID currentUserId , @Valid @RequestBody UpdateCampusRequest campusRequest){
        return userService.updateCampus(campusRequest ,currentUserId);
    }
}
