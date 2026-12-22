package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.UpdateCampusRequest;
import com.campuslend.backend.dto.response.UserResponse;
import com.campuslend.backend.security.CurrentUser;
import com.campuslend.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMyProfile(@AuthenticationPrincipal Jwt jwt){
        return userService.getMyProfile(CurrentUser.id(jwt));
    }

    @PatchMapping("/me/campus")
    public UserResponse updateCampus(@AuthenticationPrincipal Jwt jwt , @Valid @RequestBody UpdateCampusRequest campusRequest){
        return userService.updateCampus(campusRequest ,CurrentUser.id(jwt));
    }
}
