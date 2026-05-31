package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleGroupEntity {

	@Id
	@NotNull
	private String articleId;

	@NotNull
	private UUID groupId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "groupId", insertable = false, updatable = false, nullable = false)
	private ContentGroupingEntity contentGrouping;

}
