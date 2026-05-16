package com.stayfit.server.domain.user.repository;

import com.stayfit.server.domain.user.entity.User;
import com.stayfit.server.domain.user.enums.SocialType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Boolean existsByUsername(String username);

    Optional<User> findByUsernameAndSocialType(String name, SocialType socialType);

    Optional<User> findByUsername(String username);

    void deleteByUsername(String username);

    Optional<User> findByEmailAndSocialType(String email, SocialType socialType);
}