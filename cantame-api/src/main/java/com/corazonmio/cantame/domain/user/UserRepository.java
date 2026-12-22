package com.corazonmio.cantame.domain.user;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.corazonmio.cantame.domain.user.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);
}
