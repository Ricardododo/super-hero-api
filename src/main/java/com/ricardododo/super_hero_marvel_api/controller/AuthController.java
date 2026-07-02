package com.ricardododo.super_hero_marvel_api.controller;

import com.ricardododo.super_hero_marvel_api.dto.AuthResponse;
import com.ricardododo.super_hero_marvel_api.dto.LoginRequest;
import com.ricardododo.super_hero_marvel_api.dto.RegisterRequest;
import com.ricardododo.super_hero_marvel_api.entity.User;
import com.ricardododo.super_hero_marvel_api.repository.UserRepository;
import com.ricardododo.super_hero_marvel_api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        // Verificar si el email ya existe
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Email ya registrado.");
        }

        // Crear nuevo usuario
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword())); // Encriptar
        user.setFullName(registerRequest.getFullName());
        user.setRole("USER"); // Por defecto, rol USER

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body("Usuario registrado exitosamente.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        // Autenticar al usuario usando AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        // Si la autenticación es exitosa, generar el token JWT
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //Obtener el objeto UserDetails del Authentication (que es el que Spring Security usa internamente)
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        //Generar el token JWT usando JwtService
        String token = jwtService.generateToken(userDetails);

        // Obtener el usuario para devolver datos adicionales
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        //Devolver la respuesta con el token y datos del usuario
        return ResponseEntity.ok(new AuthResponse(
                token,
                user.getEmail(),
                user.getFullName(),
                user.getRole()
        ));
    }
}
