package com.servicehub.servicehub_api.v1;

import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface OfferingRepository extends JpaRepository<Offering,Long>, JpaSpecificationExecutor<Offering> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from Offering s where s.id=:id") Optional<Offering> locked(Long id);
 List<Offering> findByProviderId(Long id);
}
