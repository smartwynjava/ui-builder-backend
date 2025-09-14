package com.uibuilder.domain.variable;

import java.util.List;

import com.uibuilder.domain.model.VariableEntity;

public interface IVariableManager {

	VariableEntity foundVariableByPageId(Integer pageId, String variableName);

	VariableEntity create(VariableEntity variable);

	VariableEntity foundByVariableId(int variableId);

	void delete(VariableEntity foundvariable);

	List<VariableEntity> getVariableByPageId(int pageId);

	VariableEntity findByVariableId(int variableId);

	VariableEntity update(VariableEntity variable);

	VariableEntity foundByVariableIdAndVariableName(int id, String variableName);

}
