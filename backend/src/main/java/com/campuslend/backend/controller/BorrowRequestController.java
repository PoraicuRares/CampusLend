package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.CreateBorrowRequestRecord;
import com.campuslend.backend.dto.response.BorrowRequestResponse;
import com.campuslend.backend.entity.enums.Campus;
import com.campuslend.backend.security.CurrentUser;
import com.campuslend.backend.service.BorrowRequestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Currency;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/requests")
public class BorrowRequestController {
    private final BorrowRequestService requestService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public BorrowRequestResponse createRequest(@Valid @RequestBody CreateBorrowRequestRecord borrowRequestRecord , @AuthenticationPrincipal Jwt jwt){
        return requestService.createRequest(borrowRequestRecord,CurrentUser.id(jwt));
    }

    @GetMapping
    public Page<BorrowRequestResponse> getFeed(
            @RequestParam Campus campus,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ){
        return requestService.getFeed(campus, search, PageRequest.of(page , size));
    }

    @GetMapping("/{borrowRequestId}")
    public BorrowRequestResponse getRequestById(@PathVariable UUID borrowRequestId){
        return requestService.getRequestById(borrowRequestId);
    }

    @GetMapping("/mine")
    public List<BorrowRequestResponse> getMyRequests(@AuthenticationPrincipal Jwt jwt){
        return requestService.getMyRequests(CurrentUser.id(jwt));
    }
}
