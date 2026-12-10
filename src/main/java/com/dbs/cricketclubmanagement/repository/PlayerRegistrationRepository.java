
package com.dbs.cricketclubmanagement.repository;

import com.dbs.cricketclubmanagement.entity.PlayerRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerRegistrationRepository
        extends JpaRepository<PlayerRegistration, Long> {

    List<PlayerRegistration> findByStatusOrderBySubmittedAtDesc(String status);

    boolean existsByEmailAndStatus(String email, String status);
}
