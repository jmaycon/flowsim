package edu.jmaycon.flowsim.app.product.repositories.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CuratedGroupEntity {

	@Id
	private UUID curatedContentTemplateId;

	private UUID groupId;

}
