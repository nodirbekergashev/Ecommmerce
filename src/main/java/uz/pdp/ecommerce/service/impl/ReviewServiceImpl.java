package uz.pdp.ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uz.pdp.ecommerce.dto.review.ReviewRequestDto;
import uz.pdp.ecommerce.dto.review.ReviewResponseDto;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.Review;
import uz.pdp.ecommerce.entity.User;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.mapper.ReviewMapper;
import uz.pdp.ecommerce.repository.ProductRepository;
import uz.pdp.ecommerce.repository.ReviewRepository;
import uz.pdp.ecommerce.repository.UserRepository;
import uz.pdp.ecommerce.service.ReviewService;


@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public ReviewResponseDto createReview(ReviewRequestDto requestDto) {
        Product product = productRepository.findById(requestDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + requestDto.getProductId()));
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + requestDto.getUserId()));

        Review review = reviewMapper.toEntity(requestDto);
        review.setProduct(product);
        review.setUser(user);
        review = reviewRepository.save(review);
        return reviewMapper.toDto(review);
    }

    @Override
    public ReviewResponseDto getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + id));
        return reviewMapper.toDto(review);
    }

    @Override
    public Page<ReviewResponseDto> getReviewsByProductId(Long productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable)
                .map(reviewMapper::toDto);
    }

    @Override
    public Page<ReviewResponseDto> getReviewsByUserId(Long userId, Pageable pageable) {
        return reviewRepository.findByUserId(userId, pageable)
                .map(reviewMapper::toDto);
    }

    @Override
    public ReviewResponseDto updateReview(Long id, ReviewRequestDto requestDto) {
        Review existingReview = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + id));

        Product product = productRepository.findById(requestDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + requestDto.getProductId()));
        User user = userRepository.findById(requestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + requestDto.getUserId()));

        existingReview.setRating(requestDto.getRating());
        existingReview.setComment(requestDto.getComment());
        existingReview.setProduct(product);
        existingReview.setUser(user);

        existingReview = reviewRepository.save(existingReview);
        return reviewMapper.toDto(existingReview);
    }

    @Override
    public void deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResourceNotFoundException("Review not found with ID: " + id);
        }
        reviewRepository.deleteById(id);
    }
}
