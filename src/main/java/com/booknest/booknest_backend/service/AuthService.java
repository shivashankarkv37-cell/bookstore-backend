package com.booknest.booknest_backend.service;

import com.booknest.booknest_backend.dto.LoginRequest;
import com.booknest.booknest_backend.dto.LoginResponse;
import com.booknest.booknest_backend.dto.RegisterRequest;
import com.booknest.booknest_backend.entity.Cart;
import com.booknest.booknest_backend.entity.Users;
import com.booknest.booknest_backend.exception.ResourceNotFoundException;
import com.booknest.booknest_backend.repository.CartRepository;
import com.booknest.booknest_backend.repository.UsersRepository;
import com.booknest.booknest_backend.security.CustomUserDetails;
import com.booknest.booknest_backend.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsersRepository usersRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsersRepository usersRepository,
            CartRepository cartRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.usersRepository = usersRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest request) {

        if (usersRepository.existsByEmail(
                request.email())) {

            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        Users user = new Users();

        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPassword(
                passwordEncoder.encode(request.password())
        );
        user.setRole("USER");

        Users savedUser =
                usersRepository.save(user);

        Cart cart = new Cart();
        cart.setUserId(savedUser.getId());

        cartRepository.save(cart);
    }

    public LoginResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().toLowerCase(),
                        request.password()
                )
        );

        Users user =
                usersRepository.findByEmail(
                        request.email().toLowerCase()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));

        CustomUserDetails userDetails =
                new CustomUserDetails(user);

        String token =
                jwtService.generateToken(userDetails);

        return new LoginResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}