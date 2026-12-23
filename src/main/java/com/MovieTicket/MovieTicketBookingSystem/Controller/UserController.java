package com.MovieTicket.MovieTicketBookingSystem.Controller;

import org.springframework.security.core.Authentication;
import com.MovieTicket.MovieTicketBookingSystem.DTO.UserReqDto;
import com.MovieTicket.MovieTicketBookingSystem.DTO.UserResDto;
import com.MovieTicket.MovieTicketBookingSystem.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RequiredArgsConstructor
@RestController

public class UserController {

    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<UserResDto> createUser(@Valid @RequestBody UserReqDto userReqDto ){
        UserResDto userResDto = userService.createUser(userReqDto);
        return new ResponseEntity<>(userResDto, HttpStatus.CREATED);
    }

    // USER, ORGANIZER aur ADMIN apna data dekh sakte hain

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get/{id}")
    public ResponseEntity<UserResDto> getUserById(@PathVariable Long id){
        UserResDto getUser = userService.getUserById(id);
        return new ResponseEntity<>(getUser,HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('USER','ORGANIZER','ADMIN')")
    @GetMapping("/me")
    public ResponseEntity<UserResDto> getMyProfile(Authentication auth) {
        UserResDto getMe = userService.getMyProfile(auth.getName());
        return new ResponseEntity<>(getMe, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAll")
    public ResponseEntity<List<UserResDto>> getAllUser(){
        List<UserResDto> getAll = userService.getALLUser();
        return new ResponseEntity<>(getAll,HttpStatus.OK);
    }

    @PreAuthorize("('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id){
        userService.deleteUserById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }


    @PreAuthorize("('ADMIN')")
    @PutMapping("/update/{id}")
    public ResponseEntity<UserResDto> updateUserById(@Valid @RequestBody UserReqDto userReqDto ,
                                                       @PathVariable Long id){

        UserResDto udpateUser = userService.updateUserById(userReqDto,id);
        return new ResponseEntity<>(udpateUser,HttpStatus.OK);
    }


}
