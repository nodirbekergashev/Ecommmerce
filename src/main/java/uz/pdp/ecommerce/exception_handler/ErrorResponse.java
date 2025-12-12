package uz.pdp.ecommerce.exception_handler;


import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(@Schema(description = "HTTP status code", example = "404")
                            int status,
                            @Schema(description = "Error message", example = "Category not found")
                            String message) {
    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
