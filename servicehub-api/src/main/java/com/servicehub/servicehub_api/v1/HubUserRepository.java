package com.servicehub.servicehub_api.v1;

import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import com.servicehub.servicehub_api.model.Role;
public interface HubUserRepository extends JpaRepository<HubUser,Long> {
 Optional<HubUser> findByEmailIgnoreCase(String email);
 boolean existsByEmailIgnoreCase(String email);
 long countByRoleAndActiveTrue(Role role);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select u from HubUser u where u.id=:id")
 Optional<HubUser> locked(Long id);
}
