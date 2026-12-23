package com.MovieTicket.MovieTicketBookingSystem.Service;

import com.MovieTicket.MovieTicketBookingSystem.DTO.UserReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.UserResDto;
import com.MovieTicket.MovieTicketBookingSystem.Entity.UserEntity;
import com.MovieTicket.MovieTicketBookingSystem.Exception.ResourceNotFoundException;
import com.MovieTicket.MovieTicketBookingSystem.Repository.UserRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserResDto createUser( UserReqDto reqDto) {

        UserEntity user = new UserEntity();

        user.setUserName(reqDto.getUserName());
        user.setPassword(passwordEncoder.encode(reqDto.getPassword()));
        user.setAge(reqDto.getAge());
        user.setEmail(reqDto.getEmail());

        if(reqDto.getRole() == null || reqDto.getRole().isEmpty()){
            user.setRole("ROLE_USER");
        }else{
            user.setRole(reqDto.getRole());
        }
        UserEntity savedUser = userRepo.save(user);
        return mapToDto(savedUser);

    }

    private UserResDto mapToDto(UserEntity user) {

        return new UserResDto(
                 user.getId(),
                user.getUserName(),
                user.getAge(),
                user.getEmail(),
                user.getRole()
        );
    }


    @Cacheable(value = "users" , key = "#id")
    public UserResDto getUserById(Long id) {

        UserEntity user = userRepo.findById(id)
                .orElseThrow(() ->new  ResourceNotFoundException("User not found with id "+ id));

                return mapToDto(user);
    }


    @Cacheable(value = "users" , key = "#userName")
    public UserResDto getMyProfile(String userName) {

        UserEntity user = userRepo.findByUserName(userName)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with userName "+ userName));
        return mapToDto(user);
    }


    public List<UserResDto> getALLUser() {

        List<UserEntity> userList =userRepo.findAll();

        return userList.stream()
                .map(this::mapToDto)
                .toList();
    }


    @CacheEvict(value = "users" , allEntries = true)
    public void deleteUserById(Long id) {

        if(!userRepo.existsById(id)){
            throw new ResourceNotFoundException("User not found with id:" + id);
        }
        userRepo.deleteById(id);

    }

  @Caching(put = {
           @CachePut(value = "users", key = "#id"),
          @CachePut(value = "users", key = "#result.userName")
  })
    public UserResDto updateUserById(@Valid UserReqDto reqDto, Long id) {

        UserEntity user = userRepo.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id:"+ id));

        user.setUserName(reqDto.getUserName());
        user.setPassword(passwordEncoder.encode(reqDto.getPassword()));
        user.setAge(reqDto.getAge());
        user.setEmail(reqDto.getEmail());

        if(user.getRole() != null && !reqDto.getRole().isEmpty()){
            user.setRole(reqDto.getRole());
        }

UserEntity updateUser = userRepo.save(user);
         return mapToDto(updateUser);
    }
}
