package uz.pdp.ecommerce.mapper;

import org.mapstruct.Mapper;
import uz.pdp.ecommerce.dto.role.RoleResponseDto;
import uz.pdp.ecommerce.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleResponseDto toDto(Role role);
}
