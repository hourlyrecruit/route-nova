package com.routenova.userservice.repository;

import com.routenova.userservice.domain.JwksKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JwksKeyRepository extends JpaRepository<JwksKey, Long> {
    List<JwksKey> findByActiveTrue();
}