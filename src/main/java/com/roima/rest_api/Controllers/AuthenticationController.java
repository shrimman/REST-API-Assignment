package com.roima.rest_api.Controllers;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roima.rest_api.DTOs.LoginResponse;
import com.roima.rest_api.DTOs.LoginUserDto;
import com.roima.rest_api.DTOs.RegisterUserDto;
import com.roima.rest_api.Entities.User;
import com.roima.rest_api.Services.AuthenticationService;
import com.roima.rest_api.Services.JWTService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {
        private final JWTService jwtService;
        private final AuthenticationService authenticationService;

        public AuthenticationController(JWTService jwtService, AuthenticationService authenticationService) {
                this.jwtService = jwtService;
                this.authenticationService = authenticationService;
        }

        @PostMapping("/signup")
        public ResponseEntity<User> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
                User registeredUser = authenticationService.signup(registerUserDto);
                return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        }

        @PostMapping("/login")
        public ResponseEntity<LoginResponse> authenticate(@Valid @RequestBody LoginUserDto loginUserDto,
                        HttpServletResponse response) {
                User authenticatedUser = authenticationService.authenticate(loginUserDto);
                String jwtToken = jwtService.generateToken(authenticatedUser);

                ResponseCookie cookie = ResponseCookie.from("JWT-TOKEN", jwtToken)
                                .httpOnly(true)
                                .secure(false)
                                .path("/")
                                .maxAge(jwtService.getExpirationTime() / 1000)
                                .sameSite("Lax")
                                .build();

                LoginResponse loginResponse = new LoginResponse()
                                .setToken(jwtToken)
                                .setExpiresIn(jwtService.getExpirationTime());

                return ResponseEntity.ok()
                                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                                .body(loginResponse);
        }

}