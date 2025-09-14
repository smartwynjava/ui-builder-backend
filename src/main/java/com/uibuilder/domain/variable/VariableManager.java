package com.uibuilder.domain.variable;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.IVariableRepository;
import com.uibuilder.domain.model.VariableEntity;

@Repository
public class VariableManager implements IVariableManager {

	@Autowired
	IVariableRepository variableRepo;

	@Override
	public VariableEntity foundVariableByPageId(Integer pageId, String variableName) {
		Optional<VariableEntity> variable = variableRepo.findByPageIdAndVariableName(pageId, variableName);
		if (variable.isPresent()) {
			return variable.get();
		} else {
			return null;
		}
	}

	@Override
	public VariableEntity create(VariableEntity variable) {
		return variableRepo.save(variable);
	}

	@Override
	public VariableEntity foundByVariableId(int variableId) {
		Optional<VariableEntity> variable = variableRepo.findById(variableId);
		if (variable.isPresent()) {
			return variable.get();
		} else {
			return null;
		}
	}

	@Override
	public void delete(VariableEntity foundvariable) {
		variableRepo.delete(foundvariable);
	}

	@Override
	public List<VariableEntity> getVariableByPageId(int pageId) {
		return variableRepo.findByPageId(pageId);
	}

	@Override
	public VariableEntity findByVariableId(int variableId) {
		Optional<VariableEntity> variableDetailsById = variableRepo.findById(variableId);
		if (variableDetailsById.isPresent()) {
			VariableEntity getExistingVariable = variableDetailsById.get();
			return getExistingVariable;
		} else {
			return null;
		}
	}

	@Override
	public VariableEntity update(VariableEntity variable) {
		return variableRepo.save(variable);
	}

	@Override
	public VariableEntity foundByVariableIdAndVariableName(int id, String variableName) {
		Optional<VariableEntity> variable = variableRepo.findByIdAndVariableName(id, variableName);
		if (variable.isPresent()) {
			return variable.get();
		} else {
			return null;
		}
	}

}
