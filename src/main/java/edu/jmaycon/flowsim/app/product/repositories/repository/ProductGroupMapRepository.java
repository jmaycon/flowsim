package edu.jmaycon.flowsim.app.product.repositories.repository;

import edu.jmaycon.flowsim.app.product.repositories.entity.ProductGroupMapEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductGroupMapRepository extends JpaRepository<ProductGroupMapEntity, UUID> {

	List<ProductGroupMapEntity> findAllByProductId(UUID productId);

}
