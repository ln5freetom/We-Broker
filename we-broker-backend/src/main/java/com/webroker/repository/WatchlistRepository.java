package com.webroker.repository;

import com.webroker.domain.entity.User;
import com.webroker.domain.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    Optional<Watchlist> findByUser(User user);
    Optional<Watchlist> findByUserId(Long userId);
}
