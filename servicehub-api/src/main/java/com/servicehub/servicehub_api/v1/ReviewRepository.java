package com.servicehub.servicehub_api.v1;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.*;
public interface ReviewRepository extends JpaRepository<Review,Long> {
 boolean existsByRequestId(Long id);
 Page<Review> findByRequestServiceId(Long id, Pageable page);
}
