package com.uibuilder.application.variable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.uibuilder.application.variable.dto.UpdateVariableInput;
import com.uibuilder.application.variable.dto.UpdateVariableOutput;
import com.uibuilder.application.variable.dto.VariableCreationInput;
import com.uibuilder.application.variable.dto.VariableCreationOutput;
import com.uibuilder.application.variable.dto.VariableDetailsOutput;
import com.uibuilder.domain.model.VariableEntity;
import com.uibuilder.domain.variable.IVariableManager;

@Service
public class VariableAppService implements IVariableAppService {

	@Autowired
	IVariableManager variableManager;

	@Autowired
	ModelMapper mapper;

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public VariableCreationOutput foundVariableByPageId(Integer pageId, String variableName) {
		VariableEntity foundVariable = variableManager.foundVariableByPageId(pageId, variableName);
		if (foundVariable == null) {
			return null;
		} else {
			return mapper.map(foundVariable, VariableCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public VariableCreationOutput create(VariableCreationInput variableInput) {
		mapper.getConfiguration().setAmbiguityIgnored(true);
		VariableEntity variable = mapper.map(variableInput, VariableEntity.class);
		variable.setId(null);
		variable.setCreatedAt(LocalDateTime.now());
		VariableEntity entity = variableManager.create(variable);
		return mapper.map(entity, VariableCreationOutput.class);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public VariableCreationOutput foundByVariableId(int variableId) {
		VariableEntity foundVariable = variableManager.foundByVariableId(variableId);
		if (foundVariable == null) {
			return null;
		} else {
			return mapper.map(foundVariable, VariableCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int variableId) {
		VariableEntity foundvariable = variableManager.foundByVariableId(variableId);
		variableManager.delete(foundvariable);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<VariableDetailsOutput> getVariableDetailsByPageId(int pageId) {
		List<VariableDetailsOutput> output = new ArrayList<>();
		List<VariableEntity> variableList = variableManager.getVariableByPageId(pageId);
		if (variableList == null) {
			return output;
		} else {
			variableList.stream().forEachOrdered(variable -> {
				VariableDetailsOutput variableOutput = new VariableDetailsOutput();
				if(variable.getTargetAction().equalsIgnoreCase("model") || variable.getTargetAction().equalsIgnoreCase("input")) {
					variableOutput.setId(variable.getId());
					variableOutput.setPageId(variable.getPage().getId());
					variableOutput.setPageName(variable.getPage().getName());
					variableOutput.setProjectId(variable.getPage().getProject().getId());
					variableOutput.setProjectName(variable.getPage().getProject().getName());
					variableOutput.setVariableName(variable.getVariableName());
					variableOutput.setVariableType(variable.getVariableType());
					variableOutput.setVariableOwner(variable.getVariableOwner());
					variableOutput.setIsList(variable.getIsList());
					variableOutput.setDataValue(variable.getDataValue());
					variableOutput.setTargetAction(variable.getTargetAction());
					variableOutput.setObjectValue(variable.getObjectValue());
					variableOutput.setCreatedAt(variable.getCreatedAt());
					variableOutput.setModifiedAt(variable.getModifiedAt());
					
				} else if(variable.getTargetAction().equalsIgnoreCase("restApi")) {
					variableOutput.setId(variable.getId());
					variableOutput.setPageId(variable.getPage().getId());
					variableOutput.setPageName(variable.getPage().getName());
					variableOutput.setProjectId(variable.getPage().getProject().getId());
					variableOutput.setProjectName(variable.getPage().getProject().getName());
					variableOutput.setVariableName(variable.getVariableName());
					variableOutput.setVariableOwner(variable.getVariableOwner());
					variableOutput.setTargetAction(variable.getTargetAction());
					variableOutput.setApiURL(variable.getApiURL());
					variableOutput.setApiMethod(variable.getApiMethod());
					variableOutput.setVariableScope(variable.getVariableScope());
					variableOutput.setCreatedAt(variable.getCreatedAt());
					variableOutput.setModifiedAt(variable.getModifiedAt());
					variableOutput.setServiceName(variable.getServiceName());
					variableOutput.setMethodName(variable.getMethodName());
					variableOutput.setRequestHeaders(variable.getRequestHeaders());
					variableOutput.setRequestParams(variable.getRequestParams());
					variableOutput.setRequestBody(variable.getRequestBody());
					
				}else {
					variableOutput.setId(variable.getId());
					variableOutput.setPageId(variable.getPage().getId());
					variableOutput.setPageName(variable.getPage().getName());
					variableOutput.setProjectId(variable.getPage().getProject().getId());
					variableOutput.setProjectName(variable.getPage().getProject().getName());
					variableOutput.setVariableName(variable.getVariableName());
					variableOutput.setVariableOwner(variable.getVariableOwner());
					variableOutput.setTargetAction(variable.getTargetAction());
					variableOutput.setMethodName(variable.getMethodName());
					variableOutput.setParameters(variable.getParameters());
					variableOutput.setServiceKeyValue(variable.getServiceKeyValue());
					variableOutput.setServiceName(variable.getServiceName());
					variableOutput.setCreatedAt(variable.getCreatedAt());
					variableOutput.setModifiedAt(variable.getModifiedAt());
					
				}
				
				output.add(variableOutput);
			});
			return output;
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateVariableOutput update(int variableId, @Valid UpdateVariableInput variableInput) {
		mapper.getConfiguration().setAmbiguityIgnored(true);
		VariableEntity variable = mapper.map(variableInput, VariableEntity.class);
		VariableEntity existingVariable = variableManager.findByVariableId(variableId);
		variable.setId(variableId);
		variable.setCreatedAt(existingVariable.getCreatedAt());
		variable.setModifiedAt(LocalDateTime.now());
		VariableEntity updatedVariable = variableManager.update(variable);
		return mapper.map(updatedVariable, UpdateVariableOutput.class);
	}

	@Override
	public VariableCreationOutput foundByVariableIdAndVariableName(int id, String variableName) {
		VariableEntity existingVariable = variableManager.foundByVariableIdAndVariableName(id, variableName);
		if (existingVariable == null) {
			return null;
		} else {
			return mapper.map(existingVariable, VariableCreationOutput.class);
		}
	}

}
