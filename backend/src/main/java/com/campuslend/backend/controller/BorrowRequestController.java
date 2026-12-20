package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.CreateBorrowRequestRecord;
import com.campuslend.backend.dto.response.BorrowRequestResponse;
import com.campuslend.backend.entity.enums.Campus;
import com.campuslend.backend.service.BorrowRequestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/borrowrequests")
public class BorrowRequestController {
    private final BorrowRequestService requestService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/requests")
    public BorrowRequestResponse createRequest(@Valid @RequestBody CreateBorrowRequestRecord borrowRequestRecord , @RequestHeader("X-User-Id")UUID currentUserId){
        return requestService.createRequest(borrowRequestRecord,currentUserId);
    }

    @GetMapping("/requests")
    public Page<BorrowRequestResponse> getFeed(
            @RequestParam Campus campus,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size
    ){
        return requestService.getFeed(campus, search, PageRequest.of(page , size));
    }

    @GetMapping("/requests/{borrowRequestId}")
    public BorrowRequestResponse getRequestById(@PathVariable UUID borrowRequestId){
        return requestService.getRequestById(borrowRequestId);
    }

    @GetMapping("/requests/mine")
    public List<BorrowRequestResponse> getMyRequests(@RequestHeader("X-User-Id") UUID currentUserId){
        return requestService.getMyRequests(currentUserId);
    }
}
