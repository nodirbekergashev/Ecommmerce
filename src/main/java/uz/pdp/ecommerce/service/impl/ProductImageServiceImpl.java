package uz.pdp.ecommerce.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.ecommerce.dto.product.ProductImageCreateDto;
import uz.pdp.ecommerce.dto.product.ProductImageResponseDto;
import uz.pdp.ecommerce.dto.product.ProductImageUpdateDto;
import uz.pdp.ecommerce.entity.Product;
import uz.pdp.ecommerce.entity.ProductImage;
import uz.pdp.ecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.ecommerce.repository.ProductImageRepository;
import uz.pdp.ecommerce.repository.ProductRepository;
import uz.pdp.ecommerce.service.FileStorageService;
import uz.pdp.ecommerce.service.ProductImageService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageRepository imageRepository;
    private final ProductRepository productRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public void addImages(Long productId, List<MultipartFile> files) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));


        int position = 1;

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            String imageUrl;
            try {
                imageUrl = fileStorageService.store(file, productId.toString());
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image", e);
            }

            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setUrl(imageUrl);
            image.setPosition(position + i);
            image.setPrimary(i == 0 && product.getImages().isEmpty());

            imageRepository.save(image);
        }
    }

    @Override
    @Transactional
    public void deleteImage(Long productId, Long imageId) {
        ProductImage img = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found"));

        if (!img.getProduct().getId().equals(productId)) {
            throw new IllegalArgumentException("Image does not belong to product");
        }

        imageRepository.delete(img);
    }

    @Override
    @Transactional
    public void setPrimaryImage(Long productId, Long imageId) {
        ProductImage image = imageRepository.findById(imageId).orElseThrow(() -> new ResourceNotFoundException("Image", imageId));
        if (!image.getProduct().getId().equals(productId)) {
            throw new IllegalArgumentException("Image does not belong to product");
        }
        List<ProductImage> images = imageRepository.findAllByProductId(productId);
        for (ProductImage productImage : images) {
            if (productImage.equals(image)) {
                productImage.setPrimary(true);
            } else {
                productImage.setPrimary(false);
            }
        }
        imageRepository.saveAll(images);
    }

    @Override
    public void updateImages(Long productId, List<ProductImageUpdateDto> imageDtos) {
        if (imageDtos.isEmpty()) {
            return;
        }

        List<ProductImage> images = new ArrayList<>();
        for (ProductImageUpdateDto dto : imageDtos) {
            ProductImage img = imageRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Image not found"));
            if (!img.getProduct().getId().equals(productId)) {
                throw new IllegalArgumentException("Image does not belong to product");
            }
            img.setUrl(dto.getUrl());
            img.setPrimary(dto.isPrimary());
            img.setAltText(dto.getAltText());
            img.setPosition(dto.getPosition());
            images.add(img);
        }
        imageRepository.saveAll(images);
    }

    @Override
    public List<ProductImageResponseDto> getImages(Long productId) {
        return imageRepository.findByProductId(productId)
                .stream()
                .filter(img -> !img.isDeleted())
                .map(img -> new ProductImageResponseDto(img.getId(), img.getUrl(), img.getAltText(), img.isPrimary(), img.getPosition()))
                .toList();
    }
}
