package mz.gov.boaneconecta.auth.service;

import mz.gov.boaneconecta.auth.entity.RefreshToken;
import mz.gov.boaneconecta.auth.payload.request.ChangePasswordRequest;
import mz.gov.boaneconecta.auth.payload.request.LoginRequest;
import mz.gov.boaneconecta.auth.payload.request.RegisterRequest;
import mz.gov.boaneconecta.auth.payload.response.AuthResponse;
import mz.gov.boaneconecta.core.security.JwtService;
import mz.gov.boaneconecta.core.security.UserDetailsImpl;
import mz.gov.boaneconecta.roles.entity.Role;
import mz.gov.boaneconecta.roles.entity.RoleName;
import mz.gov.boaneconecta.roles.entity.UserRole;
import mz.gov.boaneconecta.roles.repository.RoleRepository;
import mz.gov.boaneconecta.roles.repository.UserRoleRepository;
import mz.gov.boaneconecta.users.entity.User;
import mz.gov.boaneconecta.users.entity.UserStatus;
import mz.gov.boaneconecta.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse registerCitizen(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .emailVerified(false)
                .build();

        userRepository.save(user);

        Role citizenRole = roleRepository.findByName(RoleName.CITIZEN)
                .orElseThrow(() -> new RuntimeException("Error: Role CITIZEN is not found."));

        UserRole userRole = UserRole.builder()
                .user(user)
                .role(citizenRole)
                .build();
        userRoleRepository.save(userRole);

        // Authenticate the newly registered user to generate tokens
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String jwt = jwtService.generateJwtToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return AuthResponse.builder()
                .accessToken(jwt)
                .refreshToken(refreshToken.getTokenHash())
                .expiresIn(jwtService.getClaimsFromJwtToken(jwt).getExpiration().getTime() / 1000)
                .user(AuthResponse.UserInfo.builder()
                        .id(userDetails.getId())
                        .fullName(user.getFullName())
                        .email(userDetails.getEmail())
                        .roles(roles)
                        .build())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found."));

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String jwt = jwtService.generateJwtToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return AuthResponse.builder()
                .accessToken(jwt)
                .refreshToken(refreshToken.getTokenHash())
                .expiresIn(jwtService.getClaimsFromJwtToken(jwt).getExpiration().getTime() / 1000)
                .user(AuthResponse.UserInfo.builder()
                        .id(userDetails.getId())
                        .fullName(user.getFullName())
                        .email(userDetails.getEmail())
                        .roles(roles)
                        .build())
                .build();
    }

    @Transactional
    public AuthResponse refreshToken(String requestRefreshToken) {
        RefreshToken refreshToken = refreshTokenService.findByToken(requestRefreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh Token is not in database!"));

        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();
        UserDetailsImpl userDetails = UserDetailsImpl.build(user, userRoleRepository.findByUser(user).stream()
                .map(ur -> ur.getRole().getName().name())
                .collect(Collectors.toList()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String newAccessToken = jwtService.generateJwtToken(authentication);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken.getTokenHash())
                .expiresIn(jwtService.getClaimsFromJwtToken(newAccessToken).getExpiration().getTime() / 1000)
                .user(AuthResponse.UserInfo.builder()
                        .id(userDetails.getId())
                        .fullName(user.getFullName())
                        .email(userDetails.getEmail())
                        .roles(userDetails.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toList()))
                        .build())
                .build();
    }

    @Transactional
    public void logout(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
        refreshTokenService.deleteByUser(user);
    }

    public UserDetailsImpl getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            return (UserDetailsImpl) authentication.getPrincipal();
        }
        throw new RuntimeException("No authenticated user found.");
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Old password does not match.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
