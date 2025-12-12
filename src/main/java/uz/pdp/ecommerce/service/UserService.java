package uz.pdp.ecommerce.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.pdp.ecommerce.dto.user.UserCreateDto;
import uz.pdp.ecommerce.dto.user.UserResponseDto;
import uz.pdp.ecommerce.dto.user.UserUpdateDto;
import uz.pdp.ecommerce.entity.User;

import java.util.List;

public interface UserService {

    UserResponseDto save(UserCreateDto dto);

    UserResponseDto update(Long id, UserUpdateDto dto);

    void delete(Long id);

    UserResponseDto getById(Long id);

    Page<UserResponseDto> getAll(Pageable pageable);
    User findByUsername(String username);

    User findById(Long id);

    UserResponseDto getCurrentUser();
}
