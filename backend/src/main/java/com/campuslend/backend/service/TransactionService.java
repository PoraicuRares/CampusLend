package com.campuslend.backend.service;

import com.campuslend.backend.dto.request.CreateOfferRequest;
import com.campuslend.backend.dto.request.RatingRequest;
import com.campuslend.backend.dto.response.TransactionResponse;
import com.campuslend.backend.entity.BorrowRequest;
import com.campuslend.backend.entity.Transaction;
import com.campuslend.backend.entity.User;
import com.campuslend.backend.entity.enums.TransactionStatus;
import com.campuslend.backend.exception.BadRequestException;
import com.campuslend.backend.exception.ConflictException;
import com.campuslend.backend.exception.ForbiddenException;
import com.campuslend.backend.exception.ResourceNotFoundException;
import com.campuslend.backend.mapper.TransactionMapper;
import com.campuslend.backend.repository.BorrowRequestRepository;
import com.campuslend.backend.repository.TransactionRepository;
import com.campuslend.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private static final Integer KARMA_POINTS_PER_LEND = 10;
    private final TransactionMapper transactionMapper;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BorrowRequestRepository borrowRequestRepository;

    @Transactional
    public TransactionResponse createOffer(CreateOfferRequest createOfferRequest, UUID currentUserId, UUID borrowRequestId) {
        BorrowRequest request = borrowRequestRepository.findByIdWithRequester(borrowRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow request not found"));

        if (!request.isActive()) {
            throw new ConflictException("The request is not active anymore");
        }

        if (request.getRequester().getId().equals(currentUserId)) {
            throw new BadRequestException("You cannot offer to lend on your own request");
        }

        if (transactionRepository.existsByBorrowRequestIdAndLenderIdAndStatus(borrowRequestId, currentUserId, TransactionStatus.PENDING)) {
            throw new ConflictException("You already offered on this request");
        }

        User lender = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Transaction transaction = transactionMapper.toEntity(createOfferRequest);
        transaction.setBorrowRequest(request);
        transaction.setLender(lender);
        Transaction saved = transactionRepository.saveAndFlush(transaction);
        return transactionMapper.toResponse(saved, null);
    }

    @Transactional
    public TransactionResponse cancelOffer(UUID currentUserId , UUID transactionId){
        Transaction transaction = findTransactionOrThrow(transactionId);

        requireLender(transaction, currentUserId);

        requireStatus(transaction, TransactionStatus.PENDING);
        transaction.setStatus(TransactionStatus.CANCELLED);

        return transactionMapper.toResponse(transaction , null);
    }

    @Transactional
    public TransactionResponse rejectOffer(UUID currentUserId , UUID transactionId){
        Transaction transaction = findTransactionOrThrow(transactionId);
        requireRequester(transaction, currentUserId);
        requireStatus(transaction, TransactionStatus.PENDING);

        transaction.setStatus(TransactionStatus.REJECTED);
        return transactionMapper.toResponse(transaction , null);
    }

    @Transactional
    public TransactionResponse acceptOffer(UUID currentUserId , UUID transactionId){
        Transaction transaction = findTransactionOrThrow(transactionId);
        requireRequester(transaction, currentUserId);
        requireStatus(transaction, TransactionStatus.PENDING);

        if(!transaction.getBorrowRequest().isActive()){
            throw new ConflictException("The request is not available anymore");
        }


        transaction.setStatus(TransactionStatus.ACCEPTED);

        LocalDateTime now = LocalDateTime.now();
        transaction.setAcceptedAt(now);
        transaction.setReturnDeadline(now.plus(transaction.getLoanDuration().getDuration()));
        transaction.getBorrowRequest().setActive(false);

        transactionRepository.updateOtherOffersStatus(
                transaction.getBorrowRequest().getId(),
                transactionId,TransactionStatus.PENDING,
                TransactionStatus.REJECTED);

        return transactionMapper.toResponse(transaction,resolveContactPhone(transaction,currentUserId));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getInbox(UUID currentUserId){
        return toResponses(transactionRepository.findInbox(currentUserId,TransactionStatus.PENDING) ,currentUserId);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getOffersForRequest(UUID currentUserId , UUID borrowRequestId){
        BorrowRequest request = borrowRequestRepository.findById(borrowRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));
        if(!request.getRequester().getId().equals(currentUserId)){
            throw new ForbiddenException("You can only view your own requests");
        }
        return toResponses(transactionRepository.findOffersForRequest(borrowRequestId) , currentUserId);
    }


    @Transactional(readOnly = true)
    public List<TransactionResponse> getMyLends(UUID currentUserId){
        return toResponses( transactionRepository.findMyLends(currentUserId) , currentUserId);
    }

    @Transactional
    public TransactionResponse confirmReturn(UUID currentUserId , UUID transactionId){
        Transaction transaction = findTransactionOrThrow(transactionId);
        requireLender(transaction , currentUserId);
        requireStatus(transaction,TransactionStatus.ACCEPTED);

        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(LocalDateTime.now());
        userRepository.rewardUserForCompletedLend(currentUserId, KARMA_POINTS_PER_LEND);
        return transactionMapper.toResponse(transaction,resolveContactPhone(transaction,currentUserId));
    }

    @Transactional
    public TransactionResponse rateLender(RatingRequest ratingRequest, UUID currentUserId , UUID transactionId){
        Transaction transaction = findTransactionOrThrow(transactionId);
        requireRequester(transaction , currentUserId);
        requireStatus(transaction , TransactionStatus.COMPLETED);
        if(transaction.getRating() != null){
            throw new ConflictException("This transaction already has a rating");
        }
        transaction.setRating(ratingRequest.rating());
        userRepository.addRatingToAverage(transaction.getLender().getId() , ratingRequest.rating());
        return transactionMapper.toResponse(transaction , resolveContactPhone(transaction,currentUserId));
    }

    private Transaction findTransactionOrThrow(UUID transactionId){
        return transactionRepository.findByIdWithDetails(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
    }

    private void requireRequester(Transaction transaction , UUID currentUserId ){
        if(!transaction.getBorrowRequest().getRequester().getId().equals(currentUserId)){
            throw new ForbiddenException("You can only perform this action on your own requests");
        }
    }

    private void requireLender(Transaction transaction , UUID currentUserId ){
        if(!transaction.getLender().getId().equals(currentUserId)){
            throw new ForbiddenException("You can only perform this action on your own offers");
        }
    }

    private void requireStatus(Transaction transaction, TransactionStatus expectedStatus){
        if(transaction.getStatus() != expectedStatus){
            throw new ConflictException("Transaction must be " + expectedStatus);
        }
    }

    private String resolveContactPhone(Transaction transaction, UUID currentUserId){
        if(transaction.getStatus() != TransactionStatus.ACCEPTED){
            return null;
        }
        if(transaction.getLender().getId().equals(currentUserId)){
            return transaction.getBorrowRequest().getRequester().getPhoneNumber();
        }
        return transaction.getLender().getPhoneNumber();
    }

    private List<TransactionResponse> toResponses(List<Transaction> transactions ,UUID currentUserId){
        return transactions.stream()
                .map(t->transactionMapper.toResponse(t,resolveContactPhone(t , currentUserId)))
                .toList();
    }
}