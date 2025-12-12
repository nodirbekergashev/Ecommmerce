package uz.pdp.ecommerce.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import uz.pdp.ecommerce.common.enums.ProductStatus;
import uz.pdp.ecommerce.dto.product.*;
import uz.pdp.ecommerce.exception_handler.ErrorResponse;
import uz.pdp.ecommerce.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.List;

@RestController
@RequestMapping("/v1/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Product Management", description = "Complete API for product lifecycle management including creation, updates, pricing, images, and inventory control")
public class ProductController {

    private final ProductService productService;

    // ====================== BASIC CRUD ======================

    @Operation(
            summary = "Create new product",
            description = "Creates a new product in the system with basic information. Requires SELLER or ADMIN privileges."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully created",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid product data or validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access - authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })

    @PostMapping
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> create(
            @Valid @RequestBody ProductCreateDto dto) { // CHANGED to @RequestBody

        // Note: The service call must also be updated to accept only the DTO
        return ResponseEntity.ok(productService.create(dto));
    }

    @Operation(
            summary = "Update existing product",
            description = "Updates the details of an existing product. All fields except ID can be modified. Requires SELLER or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product successfully updated",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid update data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found with the provided ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> update(
            @Parameter(description = "Unique identifier of the product to update", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateDto dto) {
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }

    @Operation(
            summary = "Delete product",
            description = "Permanently removes a product from the system. Requires SELLER or ADMIN role authorization."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product successfully deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Unique identifier of the product to delete", required = true, example = "1")
            @PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get product by ID",
            description = "Retrieves detailed information about a specific product including all associated data."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product details retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Product not found with the provided ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getById(
            @Parameter(description = "Unique identifier of the product to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @Operation(
            summary = "Get all products with filtering",
            description = "Retrieves a paginated list of products with optional filtering by name, category, and status."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class)))
    })
    @GetMapping
    public ResponseEntity<Page<ProductResponseDto>> getAll(
            @Parameter(description = "Filter by product name (case-insensitive partial match)", required = false, example = "laptop")
            @RequestParam(required = false) String name,
            @Parameter(description = "Filter by category ID", required = false, example = "5")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Filter by product status", required = false)
            @RequestParam(required = false) ProductStatus status,
            @Parameter(description = "Pagination configuration including page, size, and sort", required = false)
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {


        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);


        Pageable pageable = PageRequest.of(page, size, sortObject);

        return ResponseEntity.ok(productService.getAllProducts(name, categoryId, status, pageable));
    }

//    @Operation(
//            summary = "Get all products with filtering",
//            description = "Retrieves a paginated list of products with optional filtering by name, category, and status."
//    )
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
//                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class)))
//    })
//    @GetMapping
//    public ResponseEntity<Page<ProductResponseDto>> getAll(Pageable pageable) {
//        return ResponseEntity.ok(productService.getAll(pageable));
//    }

    // ====================== PRICE MANAGEMENT ======================

    @Operation(
            summary = "Update product price",
            description = "Updates the current price of a product. Creates a new entry in price history. Requires SELLER or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid price data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/price")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> updatePrice(@Valid @RequestBody PriceUpdateDto dto) {
        return ResponseEntity.ok(productService.updatePrice(dto));
    }

    @Operation(
            summary = "Add new price entry",
            description = "Adds a new price record to product's price history. Requires SELLER or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Price added successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid price data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/price")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> addNewPrice(@Valid @RequestBody PriceCreateDto dto) {
        return ResponseEntity.ok(productService.addNewPrice(dto));
    }

    // ====================== IMAGE MANAGEMENT ======================

    @Operation(
            summary = "Add images to product",
            description = "Uploads multiple image files for a product. Maximum 10 images per request. Requires SELLER or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Images added successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "No images provided or validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "413", description = "File size too large",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{productId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> addImages(
            @Parameter(description = "ID of the product to add images to", required = true, example = "1")
            @PathVariable Long productId,
            @Parameter(description = "Image files to upload (JPEG, PNG supported)", required = true)
            @RequestParam("files") List<MultipartFile> files) throws BadRequestException {

        if (files.isEmpty() || files.stream().allMatch(f -> f.isEmpty())) {
            throw new BadRequestException("At least one image file is required");
        }

        if (files.size() > 10) {
            throw new BadRequestException("Maximum 10 images allowed per request");
        }

        productService.addImages(productId, files);
        return ResponseEntity.ok(productService.getProductById(productId));
    }

    @Operation(
            summary = "Update product images",
            description = "Updates the order or metadata of existing product images. Requires SELLER role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Images updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid image data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product or images not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/image")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ProductResponseDto> updateImages(
            @Parameter(description = "ID of the product", required = true, example = "1")
            @RequestParam Long productId,
            @Parameter(description = "List of image updates with order positions", required = true)
            @RequestParam List<ProductImageUpdateDto> images) {
        return ResponseEntity.ok(productService.updateImages(productId, images));
    }

    @Operation(
            summary = "Delete product image",
            description = "Removes a specific image from a product. Requires SELLER role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image deleted successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product or image not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/image/{imageId}")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ProductResponseDto> deleteImage(
            @Parameter(description = "ID of the product", required = true, example = "1")
            @RequestParam Long productId,
            @Parameter(description = "ID of the image to delete", required = true, example = "5")
            @PathVariable Long imageId) {
        return ResponseEntity.ok(productService.deleteImage(productId, imageId));
    }

    @Operation(
            summary = "Set primary image",
            description = "Designates a specific image as the primary/featured image for a product. Requires SELLER role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Primary image set successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product or image not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/image/primary")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ProductResponseDto> setPrimaryImage(
            @Parameter(description = "ID of the product", required = true, example = "1")
            @RequestParam Long productId,
            @Parameter(description = "ID of the image to set as primary", required = true, example = "5")
            @RequestParam Long imageId) {
        return ResponseEntity.ok(productService.setPrimaryImage(productId, imageId));
    }

    // ====================== STOCK MANAGEMENT ======================

    @Operation(
            summary = "Update product stock",
            description = "Adjusts the available stock quantity for a product. Positive values increase stock, negative decrease. Requires SELLER or ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock updated successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid quantity value",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - SELLER or ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{productId}/stock")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDto> updateStock(
            @Parameter(description = "ID of the product", required = true, example = "1")
            @PathVariable Long productId,
            @Parameter(description = "Quantity adjustment (positive to add, negative to remove)", required = true, example = "50")
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(productService.updateStock(productId, quantity));
    }

    // ====================== SPECIAL QUERIES ======================

    @Operation(
            summary = "Get low stock products",
            description = "Retrieves products with stock quantity below the specified thlreshold. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Low stock products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductResponseDto>> getLowStockProducts(
            @Parameter(description = "Stock threshold value", required = false, example = "10")
            @RequestParam(defaultValue = "10") Integer threshold) {
        return ResponseEntity.ok(productService.getLowStockProducts(threshold));
    }

    @Operation(
            summary = "Search products",
            description = "Full-text search across product names, descriptions, and other text fields."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Empty search query",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDto>> search(
            @Parameter(description = "Search query string", required = true, example = "gaming laptop")
            @RequestParam String query,
            @Parameter(description = "Pagination configuration", required = false)
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);

        Pageable pageable = PageRequest.of(page, size, sortObject);
        return ResponseEntity.ok(productService.searchProducts(query, pageable));
    }

    @Operation(
            summary = "Get products by category",
            description = "Retrieves paginated products belonging to a specific category."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Category not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductResponseDto>> getByCategory(
            @Parameter(description = "ID of the category", required = true, example = "5")
            @PathVariable Long categoryId,
            @Parameter(description = "Pagination configuration", required = false)

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);


        Pageable pageable = PageRequest.of(page, size, sortObject);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }

    @Operation(
            summary = "Get active products",
            description = "Retrieves a limited list of active products, typically for homepage or featured sections."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class)))
    })
    @GetMapping("/active")
    public ResponseEntity<List<ProductResponseDto>> getActiveProducts(
            @Parameter(description = "Maximum number of products to return", required = false, example = "12")
            @RequestParam(defaultValue = "12") Integer limit) {
        return ResponseEntity.ok(productService.getActiveProducts(limit));
    }

    @Operation(
            summary = "Get products by status",
            description = "Retrieves paginated products filtered by their current status."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid status value",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<ProductResponseDto>> getByStatus(
            @Parameter(description = "Product status to filter by", required = true)
            @PathVariable ProductStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);


        Pageable pageable = PageRequest.of(page, size, sortObject);
        return ResponseEntity.ok(productService.getProductsByStatus(status, pageable));
    }

    // ====================== BULK OPERATIONS ======================

    @Operation(
            summary = "Bulk update product status",
            description = "Updates the status of multiple products in a single operation. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Status updated successfully for all products"),
            @ApiResponse(responseCode = "400", description = "Empty product list or invalid status",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Some products not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/bulk-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> bulkUpdateStatus(
            @Parameter(description = "List of product IDs to update", required = true, example = "[1, 2, 3]")
            @RequestBody List<Long> productIds,
            @Parameter(description = "New status to apply to all products", required = true)
            @RequestParam ProductStatus status) {
        productService.bulkUpdateStatus(productIds, status);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Bulk delete products",
            description = "Deletes multiple products in a single operation. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Products deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Empty product list",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Some products not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> bulkDelete(@RequestBody List<Long> productIds) {
        productService.bulkDelete(productIds);
        return ResponseEntity.noContent().build();
    }

    // ====================== STATISTICS & OTHERS ======================

    @Operation(
            summary = "Get product statistics",
            description = "Retrieves comprehensive statistics about products in the system. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductStatsDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductStatsDto> getStatistics() {
        return ResponseEntity.ok(productService.getProductStatistics());
    }

    @Operation(
            summary = "Get products for review",
            description = "Retrieves products that require administrative review/approval. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products for review retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized access",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/for-review")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ProductResponseDto>> getProductsForReview(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);


        Pageable pageable = PageRequest.of(page, size, sortObject);
        return ResponseEntity.ok(productService.getProductsForReview(pageable));
    }

    @Operation(
            summary = "Get products in category tree",
            description = "Retrieves products within a category and all its subcategories (recursive hierarchy)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Category not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/category-tree/{categoryId}")
    public ResponseEntity<Page<ProductResponseDto>> findInCategoryTree(
            @Parameter(description = "Root category ID", required = true, example = "5")
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);


        Pageable pageable = PageRequest.of(page, size, sortObject);
        return ResponseEntity.ok(productService.findProductsInCategoryTree(categoryId, pageable));
    }

    @Operation(
            summary = "Count products by category",
            description = "Returns the total number of products in a specific category."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Count retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Long.class))),
            @ApiResponse(responseCode = "404", description = "Category not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/count/category/{categoryId}")
    public ResponseEntity<Long> countByCategory(
            @Parameter(description = "ID of the category", required = true, example = "5")
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(productService.countByCategoryId(categoryId));
    }

    @Operation(
            summary = "Get products by seller",
            description = "Retrieves paginated products associated with a specific seller."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ProductResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Seller not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<Page<ProductResponseDto>> getAllBySellerManual(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,ASC") String[] sort) {

        String sortParam = (sort != null && sort.length > 0) ? sort[0] : "id,ASC";

        String[] parts = sortParam.split(",");

        String field = parts[0];
        String direction = parts.length > 1 ? parts[1] : "ASC";

        direction = direction.equalsIgnoreCase("DESC") ? "DESC" : "ASC";

        Sort sortObject = Sort.by(Sort.Direction.fromString(direction), field);

        Pageable pageable = PageRequest.of(page, size, sortObject);

        return ResponseEntity.ok(productService.getProductsBySeller(sellerId, pageable));
    }
}
