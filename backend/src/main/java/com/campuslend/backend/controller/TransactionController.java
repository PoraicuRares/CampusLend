package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.CreateOfferRequest;
import com.campuslend.backend.dto.request.RatingRequest;
import com.campuslend.backend.dto.response.TransactionResponse;
import com.campuslend.backend.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/requests/{requestId}/offers")
    public TransactionResponse createOffer(
            @Valid @RequestBody CreateOfferRequest createOfferRequest,
            @RequestHeader("X-User-Id")UUID currentUserId,
            @PathVariable UUID requestId){
        return transactionService.createOffer(createOfferRequest,currentUserId,requestId);
    }

    @PostMapping("/offers/{offerId}/cancel")
    public TransactionResponse cancelOffer(
            @RequestHeader("X-User-Id")UUID currentUserId,
            @PathVariable UUID offerId
    ){
        return transactionService.cancelOffer(currentUserId,offerId);
    }

    @PostMapping("/offers/{offerId}/reject")
    public TransactionResponse rejectOffer(
            @RequestHeader("X-User-Id") UUID currentUserId,
            @PathVariable UUID offerId
    ){
        return transactionService.rejectOffer(currentUserId,offerId);
    }

    @PostMapping("/offers/{offerId}/accept")
    public TransactionResponse acceptOffer(
            @RequestHeader("X-User-Id") UUID currentUserId,
            @PathVariable UUID offerId
    ){
        return transactionService.acceptOffer(currentUserId,offerId);
    }

    @GetMapping("/offers/inbox")
    public List<TransactionResponse> getInbox(@RequestHeader("X-User-Id") UUID currentUserId){
        return transactionService.getInbox(currentUserId);
    }

    @GetMapping("/requests/{requestId}/offers")
    public List<TransactionResponse> getOffersForRequest(
            @RequestHeader("X-User-Id") UUID currentUserId,
            @PathVariable UUID requestId
    ){
        return transactionService.getOffersForRequest(currentUserId , requestId);
    }

    @GetMapping("/offers/mine")
    public List<TransactionResponse> getMyLends(@RequestHeader("X-User-Id") UUID currentUserId){
        return transactionService.getMyLends(currentUserId);
    }

    @PostMapping("/offers/{offerId}/return")
    public TransactionResponse confirmReturn(
            @RequestHeader("X-User-Id") UUID currentUserId,
            @PathVariable UUID offerId
    ){
        return transactionService.confirmReturn(currentUserId,offerId);
    }

    @PostMapping("/offers/{offerId}/rating")
    public TransactionResponse rateLender(
            @Valid @RequestBody RatingRequest ratingRequest,
            @RequestHeader("X-User-Id") UUID currentUserId,
            @PathVariable UUID offerId
    ){
        return transactionService.rateLender(ratingRequest ,currentUserId ,offerId);
    }
}
