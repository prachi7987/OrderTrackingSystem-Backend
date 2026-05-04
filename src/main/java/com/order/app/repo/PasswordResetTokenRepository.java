package com.order.app.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.PasswordResetToken;
import com.order.app.model.User;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUser(User user);
}