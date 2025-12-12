package uz.pdp.ecommerce.mapper;

import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.review.ReviewRequestDto;
import uz.pdp.ecommerce.dto.review.ReviewResponseDto;
import uz.pdp.ecommerce.entity.Review;

@Component
public class ReviewMapper {

    public Review toEntity(ReviewRequestDto dto){
        return Review.builder()
                .rating(dto.getRating())
                .comment(dto.getComment())
                .build();
    }
    public ReviewResponseDto toDto(Review review) {
        return ReviewResponseDto.builder()
                .productId(review.getProduct().getId())
                .userId(review.getUser().getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .build();
    }

}
