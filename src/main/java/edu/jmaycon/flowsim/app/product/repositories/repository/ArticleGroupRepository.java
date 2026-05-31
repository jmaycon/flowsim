package edu.jmaycon.flowsim.app.product.repositories.repository;

import edu.jmaycon.flowsim.app.product.repositories.entity.ArticleGroupEntity;
import edu.jmaycon.flowsim.app.product.repositories.entity.CuratedGroupEntity;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ArticleGroupRepository extends JpaRepository<ArticleGroupEntity, String> {

	List<ArticleGroupEntity> findAllByGroupId(@NotNull UUID groupId);

}
