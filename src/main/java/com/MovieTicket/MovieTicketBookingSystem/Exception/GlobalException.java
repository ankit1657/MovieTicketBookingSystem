package com.MovieTicket.MovieTicketBookingSystem.Exception;


import com.MovieTicket.MovieTicketBookingSystem.DTO.ErrorResDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    // Jab koi record/resource na mile (404 NOT FOUND)
    @ExceptionHandler(ResourceNotFoundException.class)

    public ResponseEntity<ErrorResDto> handlerResourceNotFound(ResourceNotFoundException ex){
           ErrorResDto error = new ErrorResDto(
                   LocalDateTime.now(),
                   HttpStatus.NOT_FOUND.value(),
                   "not found",
                   ex.getMessage() != null ? ex.getMessage() : "Requested resource not found"
           );

           return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    // 2. Business / Lock / Payment / Cancellation errors (400 BAD REQUEST)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResDto> handleRuntimeException(RuntimeException ex) {
        ErrorResDto error = new ErrorResDto(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage() != null ? ex.getMessage() : "Invalid request"
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }


// Koi bhi unhandled ya internal error aay (500 INTERNAL SERVER ERROR)

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResDto> handleGlobalException(Exception ex){

        ErrorResDto error = new ErrorResDto(
                 LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                ex.getMessage()!= null ? ex.getMessage() : ex.toString()
        );

        return new ResponseEntity<>(error,HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // Validation Errors (@Valid fail hone par) -> Field-wise errors map return karega (400 BAD REQUEST)

    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<Map<String,String>> handleValidException(MethodArgumentNotValidException ex){

        Map<String,String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(err ->
                 errors.put(err.getField(),err.getDefaultMessage()));

        return new ResponseEntity<>(errors,HttpStatus.BAD_REQUEST);
    }

}
