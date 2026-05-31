package edu.jmaycon.flowsim.app.product.repositories.repository;

import edu.jmaycon.flowsim.app.product.repositories.entity.ProductEntity;
import edu.jmaycon.flowsim.app.product.repositories.entity.ProductGroupMapEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
}
