package com.servicehub.servicehub_api.v1;

import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface WorkOrderRepository extends JpaRepository<WorkOrder,Long>, JpaSpecificationExecutor<WorkOrder> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from WorkOrder r where r.id=:id") Optional<WorkOrder> locked(Long id);
 @Query("select count(r) from WorkOrder r where r.service.id=:id and r.status in ('PENDING','ACCEPTED','IN_PROGRESS')") long activeForService(Long id);
 @Query("select count(r) from WorkOrder r where (r.client.id=:id or r.service.provider.id=:id) and r.status in ('PENDING','ACCEPTED','IN_PROGRESS')") long activeForUser(Long id);
}
