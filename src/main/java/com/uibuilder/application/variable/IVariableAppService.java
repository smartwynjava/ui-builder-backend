package com.uibuilder.application.variable;

import java.util.List;

import javax.validation.Valid;

import com.uibuilder.application.variable.dto.UpdateVariableInput;
import com.uibuilder.application.variable.dto.UpdateVariableOutput;
import com.uibuilder.application.variable.dto.VariableCreationInput;
import com.uibuilder.application.variable.dto.VariableCreationOutput;
import com.uibuilder.application.variable.dto.VariableDetailsOutput;

public interface IVariableAppService {

	VariableCreationOutput foundVariableByPageId(Integer pageId,String variableName);

	VariableCreationOutput create(VariableCreationInput variable);

	VariableCreationOutput foundByVariableId(int variableId);

	void delete(int variableId);

	List<VariableDetailsOutput> getVariableDetailsByPageId(int pageId);

	UpdateVariableOutput update(int variableId, @Valid UpdateVariableInput input);

	VariableCreationOutput foundByVariableIdAndVariableName(int parseInt, String variableName);
	
}
