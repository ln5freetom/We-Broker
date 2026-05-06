package com.webroker.service;

import java.time.LocalDateTime;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.webroker.domain.dto.request.LoginRequest;
import com.webroker.domain.dto.request.RegisterRequest;
import com.webroker.domain.dto.response.AuthResponse;
import com.webroker.domain.dto.response.UserResponse;
import com.webroker.domain.entity.Account;
import com.webroker.domain.entity.Portfolio;
import com.webroker.domain.entity.User;
import com.webroker.domain.entity.Watchlist;
import com.webroker.domain.enums.AccountStatus;
import com.webroker.exception.BadRequestException;
import com.webroker.repository.AccountRepository;
import com.webroker.repository.PortfolioRepository;
import com.webroker.repository.UserRepository;
import com.webroker.repository.WatchlistRepository;
import com.webroker.security.JwtTokenProvider;
import com.webroker.security.UserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PortfolioRepository portfolioRepository;
    private final WatchlistRepository watchlistRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already in use");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .createdAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);

        // Create account for user
        Account account = Account.builder()
                .user(user)
                .cashBalance(java.math.BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();
        accountRepository.save(account);

        // Create portfolio for user
        Portfolio portfolio = Portfolio.builder()
                .user(user)
                .build();
        portfolioRepository.save(portfolio);

        // Create watchlist for user
        Watchlist watchlist = Watchlist.builder()
                .user(user)
                .build();
        watchlistRepository.save(watchlist);

        Authentication authentication = authenticate(request.getUsername(), request.getPassword());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtTokenProvider.generateToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        UserResponse userResponse = toUserResponse(user, account);

        return new AuthResponse(jwt, userResponse);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticate(request.getUsernameOrEmail(), request.getPassword());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtTokenProvider.generateToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow();
        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow();

        UserResponse userResponse = toUserResponse(user, account);

        return new AuthResponse(jwt, userResponse);
    }

    private Authentication authenticate(String usernameOrEmail, String password) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(usernameOrEmail, password)
        );
    }

    private UserResponse toUserResponse(User user, Account account) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                account.getCashBalance(),
                user.getCreatedAt()
        );
    }
}
