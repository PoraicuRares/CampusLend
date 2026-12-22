package com.campuslend.backend.service;

import com.campuslend.backend.dto.request.LoginRequest;
import com.campuslend.backend.dto.request.RegisterRequest;
import com.campuslend.backend.dto.request.UpdateCampusRequest;
import com.campuslend.backend.dto.response.AuthResponse;
import com.campuslend.backend.dto.response.UserResponse;
import com.campuslend.backend.entity.User;
import com.campuslend.backend.exception.*;
import com.campuslend.backend.mapper.UserMapper;
import com.campuslend.backend.repository.UserRepository;
import com.campuslend.backend.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional
    public AuthResponse register(RegisterRequest registerRequest){
        if(userRepository.existsByEmail(registerRequest.email())){
            throw new ConflictException("A user with this email already exists");
        }
        if(userRepository.existsByPhoneNumber(registerRequest.phoneNumber())){
            throw new ConflictException("A user with this phone number already exists");
        }
        User user = userMapper.toEntity(registerRequest);
        user.setPassword(passwordEncoder.encode(registerRequest.password()));
        userRepository.saveAndFlush(user);

        String token = tokenService.generateToken(user);
        return new AuthResponse(token , userMapper.toResponse(user));
    }

    @Transactional
    public UserResponse updateCampus(UpdateCampusRequest campusRequest, UUID currentUserId ){
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setCampus(campusRequest.campus());
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getMyProfile(UUID currentUserId){
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userMapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest){
        String errorMessage = "Invalid email or password";
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new UnauthorizedException(errorMessage));
        if(!passwordEncoder.matches(
                loginRequest.password(),
                user.getPassword()
        )){
            throw new UnauthorizedException(errorMessage);
        }

        String token = tokenService.generateToken(user);
        return new AuthResponse(token , userMapper.toResponse(user));

    }


}
