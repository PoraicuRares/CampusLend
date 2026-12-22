package com.campuslend.backend.controller;

import com.campuslend.backend.dto.request.CreateOfferRequest;
import com.campuslend.backend.dto.request.RatingRequest;
import com.campuslend.backend.dto.response.TransactionResponse;
import com.campuslend.backend.security.CurrentUser;
import com.campuslend.backend.service.TransactionService;
import com.nimbusds.jwt.JWT;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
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
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID requestId){
        return transactionService.createOffer(createOfferRequest, CurrentUser.id(jwt),requestId);
    }

    @PostMapping("/offers/{offerId}/cancel")
    public TransactionResponse cancelOffer(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID offerId
    ){
        return transactionService.cancelOffer(CurrentUser.id(jwt),offerId);
    }

    @PostMapping("/offers/{offerId}/reject")
    public TransactionResponse rejectOffer(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID offerId
    ){
        return transactionService.rejectOffer(CurrentUser.id(jwt),offerId);
    }

    @PostMapping("/offers/{offerId}/accept")
    public TransactionResponse acceptOffer(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID offerId
    ){
        return transactionService.acceptOffer(CurrentUser.id(jwt),offerId);
    }

    @GetMapping("/offers/inbox")
    public List<TransactionResponse> getInbox(@AuthenticationPrincipal Jwt jwt){
        return transactionService.getInbox(CurrentUser.id(jwt));
    }

    @GetMapping("/requests/{requestId}/offers")
    public List<TransactionResponse> getOffersForRequest(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID requestId
    ){
        return transactionService.getOffersForRequest(CurrentUser.id(jwt) , requestId);
    }

    @GetMapping("/offers/mine")
    public List<TransactionResponse> getMyLends(@AuthenticationPrincipal Jwt jwt){
        return transactionService.getMyLends(CurrentUser.id(jwt));
    }

    @PostMapping("/offers/{offerId}/return")
    public TransactionResponse confirmReturn(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID offerId
    ){
        return transactionService.confirmReturn(CurrentUser.id(jwt),offerId);
    }

    @PostMapping("/offers/{offerId}/rating")
    public TransactionResponse rateLender(
            @Valid @RequestBody RatingRequest ratingRequest,
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID offerId
    ){
        return transactionService.rateLender(ratingRequest ,CurrentUser.id(jwt) ,offerId);
    }
}
