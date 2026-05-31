package edu.jmaycon.flowsim.app.product.repositories.repository;

import edu.jmaycon.flowsim.app.product.repositories.entity.ContentGroupingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ContentGroupingRepository extends JpaRepository<ContentGroupingEntity, UUID> {
}
