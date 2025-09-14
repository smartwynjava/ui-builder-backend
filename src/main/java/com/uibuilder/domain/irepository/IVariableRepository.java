package com.uibuilder.domain.irepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.VariableEntity;

public interface IVariableRepository extends JpaRepository<VariableEntity, Integer> {

	Optional<VariableEntity> findByPageId(Integer pageId);

	Optional<VariableEntity> findByPageIdAndVariableName(Integer pageId, String variableName);
	
	List<VariableEntity> findByPageId(int projectId);

	Optional<VariableEntity> findByIdAndVariableName(int id, String variableName);

}
