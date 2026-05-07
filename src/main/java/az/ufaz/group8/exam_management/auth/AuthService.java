package az.ufaz.group8.exam_management.auth;

import az.ufaz.group8.exam_management.auth.dto.AuthResponse;
import az.ufaz.group8.exam_management.auth.dto.LoginRequest;
import az.ufaz.group8.exam_management.auth.dto.RegisterRequest;
import az.ufaz.group8.exam_management.exception.BadRequestException;
import az.ufaz.group8.exam_management.exception.ResourceNotFoundException;
import az.ufaz.group8.exam_management.group.Group;
import az.ufaz.group8.exam_management.group.GroupRepository;
import az.ufaz.group8.exam_management.user.Role;
import az.ufaz.group8.exam_management.user.User;
import az.ufaz.group8.exam_management.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email already registered");
        }

        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role. Valid roles are: TEACHER, STUDENT");
        }

        Group group = null;

        if (role == Role.STUDENT && request.getGroupNumber() != null) {
            group = groupRepository.findByGroupNumber(request.getGroupNumber())
                    .orElseThrow(() -> new ResourceNotFoundException("Group not found with number: " + request.getGroupNumber()));
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .group(group)
                .build();

        userRepository.save(user);

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                org.springframework.security.core.authority.AuthorityUtils.createAuthorityList("ROLE_" + role)
        );
        String token = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder().token(token).build();
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception e) {
            throw new BadRequestException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                org.springframework.security.core.authority.AuthorityUtils.createAuthorityList("ROLE_" + user.getRole())
        );
        String token = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder().token(token).build();
    }
}

