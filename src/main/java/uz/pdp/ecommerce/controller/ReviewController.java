package uz.pdp.ecommerce.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.ecommerce.dto.review.ReviewRequestDto;
import uz.pdp.ecommerce.dto.review.ReviewResponseDto;
import uz.pdp.ecommerce.service.ReviewService;

@RestController
@RequestMapping("/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Review", description = "APIs for managing reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "Create a new review", description = "Creates a new review for a product by a user.")
    @PostMapping
    public ResponseEntity<ReviewResponseDto> createReview(@Valid @RequestBody ReviewRequestDto requestDto) {
        ReviewResponseDto responseDto = reviewService.createReview(requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @Operation(summary = "Get review by ID", description = "Retrieves a single review by its ID.")
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponseDto> getReviewById(@PathVariable Long id) {
        ReviewResponseDto responseDto = reviewService.getReviewById(id);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Get reviews by product ID", description = "Retrieves a paginated list of reviews for a specific product.")
    @GetMapping("/product/{productId}")
    public ResponseEntity<Page<ReviewResponseDto>> getReviewsByProductId(
            @PathVariable Long productId,
            Pageable pageable) {
        Page<ReviewResponseDto> responsePage = reviewService.getReviewsByProductId(productId, pageable);
        return ResponseEntity.ok(responsePage);
    }

    @Operation(summary = "Get reviews by user ID", description = "Retrieves a paginated list of reviews written by a specific user.")
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ReviewResponseDto>> getReviewsByUserId(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<ReviewResponseDto> responsePage = reviewService.getReviewsByUserId(userId, pageable);
        return ResponseEntity.ok(responsePage);
    }

    @Operation(summary = "Update a review", description = "Updates an existing review.")
    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponseDto> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDto requestDto) {
        ReviewResponseDto responseDto = reviewService.updateReview(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(summary = "Delete a review", description = "Deletes a review by its ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
