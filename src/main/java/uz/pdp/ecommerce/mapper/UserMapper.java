package uz.pdp.ecommerce.mapper;

import org.springframework.stereotype.Component;
import uz.pdp.ecommerce.dto.user.UserCreateDto;
import uz.pdp.ecommerce.dto.user.UserResponseDto;
import uz.pdp.ecommerce.dto.user.UserUpdateDto;
import uz.pdp.ecommerce.entity.User;

@Component
public class UserMapper {

    public User fromCreateDto(UserCreateDto dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        return user;
    }

    public void fromUpdateDto(User user, UserUpdateDto dto) {
        if (dto.getFullName() != null) user.setFullName(dto.getFullName());
        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPassword() != null) user.setPassword(dto.getPassword());
    }

    public UserResponseDto toDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        return dto;
    }

    public User fromResponseDto(UserResponseDto dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setFullName(dto.getFullName());
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        return user;
    }
}
