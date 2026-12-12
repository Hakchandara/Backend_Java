package kh.edu.istad.restapi.mapper;

import kh.edu.istad.restapi.dto.UserAddDto;
import kh.edu.istad.restapi.dto.UserDto;
import kh.edu.istad.restapi.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // TODO: Implement mapping logic
    // 1. Source Type -> Parameter
    // 2. Destination Type or Target Type -> Return Type
    User userAddDtoToUser(UserAddDto userAddDto);

    UserDto userToUserDto(User user);

}
