package uz.pdp.ecommerce.validator;

import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.user.UserCreateDto;
import uz.pdp.ecommerce.dto.user.UserUpdateDto;
import uz.pdp.ecommerce.exceptions.ValidationException;

@Component
public class UserValidator {

    public void validateOnCreate(UserCreateDto dto) {
        if (dto.getFullName() == null || dto.getFullName().isBlank())
            throw new ValidationException("Full name cannot be empty");

        if (dto.getUsername() == null || dto.getUsername().isBlank())
            throw new ValidationException("Username cannot be empty");

        if (dto.getEmail() == null || dto.getEmail().isBlank())
            throw new ValidationException("Email cannot be empty");

        if (dto.getPassword() == null || dto.getPassword().length() < 6)
            throw new ValidationException("Password must be at least 6 characters");
    }

    public void validateOnUpdate(UserUpdateDto dto) {
        if (dto.getPassword() != null && dto.getPassword().length() < 6)
            throw new ValidationException("Password must be at least 6 characters");
    }
}
