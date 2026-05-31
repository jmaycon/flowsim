package edu.jmaycon.flowsim.app.product.repositories.repository;

import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedContentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuratedContentRepository
		extends
			JpaRepository<CuratedContentEntity, CuratedContentEntity.CuratedContentId> {
}
