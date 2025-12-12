//package uz.pdp.ecommerce.mapper;
//
//import org.mapstruct.*;
//import uz.pdp.ecommerce.entity.Address;
//import uz.pdp.ecommerce.entity.User;
//import uz.pdp.ecommerce.dto.address.AddressCreateDto;
//import uz.pdp.ecommerce.dto.address.AddressResponseDto;
//import uz.pdp.ecommerce.dto.address.AddressUpdateDto;
//
//@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//public interface AddressMapper {
//
//    @Mapping(target = "user", source = "userId", qualifiedByName = "userIdToUser")
//    Address fromCreateDto(AddressCreateDto dto);
//
//    void updateEntityFromDto(AddressUpdateDto dto, @MappingTarget Address address);
//
//    @Mapping(target = "userId", source = "user.id")
//    @Mapping(target = "userFullName", source = "user.fullName")
//    @Mapping(target = "fullAddress", expression = "java(buildFullAddress(address))")
//    AddressResponseDto toResponseDto(Address address);
//
//    @Named("userIdToUser")
//    default User userIdToUser(Long userId) {
//        if (userId == null) {
//            return null;
//        }
//        User user = new User();
//        user.setId(userId);
//        return user;
//    }
//
//    default String buildFullAddress(Address address) {
//        if (address == null) return null;
//
//        StringBuilder sb = new StringBuilder();
//        sb.append(address.getRegion());
//
//        if (address.getDistrict() != null && !address.getDistrict().isBlank()) {
//            sb.append(", ").append(address.getDistrict());
//        }
//        if (address.getStreet() != null && !address.getStreet().isBlank()) {
//            sb.append(", ").append(address.getStreet());
//        }
//        if (address.getHouseNumber() != null && !address.getHouseNumber().isBlank()) {
//            sb.append(", house ").append(address.getHouseNumber());
//        }
//        if (address.getPostalCode() != null && !address.getPostalCode().isBlank()) {
//            sb.append(", ").append(address.getPostalCode());
//        }
//
//        String result = sb.toString();
//        return result.replaceFirst("^, ", "").trim();
//    }
//}
