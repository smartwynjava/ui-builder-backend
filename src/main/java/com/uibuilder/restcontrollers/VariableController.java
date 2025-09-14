package com.uibuilder.restcontrollers;

import java.util.List;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uibuilder.application.variable.IVariableAppService;
import com.uibuilder.application.variable.dto.UpdateVariableInput;
import com.uibuilder.application.variable.dto.UpdateVariableOutput;
import com.uibuilder.application.variable.dto.VariableCreationInput;
import com.uibuilder.application.variable.dto.VariableCreationOutput;
import com.uibuilder.application.variable.dto.VariableDetailsOutput;

@RestController
@RequestMapping("/variable")
public class VariableController {

	@Autowired
	IVariableAppService variableService;

	private static final Logger log = LoggerFactory.getLogger(VariableController.class);

	@PostMapping
	public ResponseEntity<VariableCreationOutput> create(@RequestBody VariableCreationInput variable) {
		VariableCreationOutput foundVariable = variableService.foundVariableByPageId(variable.getPageId(),
				variable.getVariableName());
		if (foundVariable != null) {
			log.error("variable name already exist for page =%s", variable.getVariableName());
			throw new EntityExistsException(
					String.format("variable name already exist for page =%s ", variable.getVariableName()));
		}
		VariableCreationOutput output = variableService.create(variable);
		return new ResponseEntity<>(output, HttpStatus.OK);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		VariableCreationOutput output = variableService.foundByVariableId(Integer.parseInt(id));
		if (output == null) {
			log.error("Variable doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Variable doesn't exist with a id =%s ", id));
		}
		variableService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}

	@GetMapping("details/{pageId}")
	public ResponseEntity<List<VariableDetailsOutput>> getVariableByPageId(@PathVariable String pageId) {
		List<VariableDetailsOutput> foundVariable = variableService
				.getVariableDetailsByPageId(Integer.parseInt(pageId));
//		if (foundVariable.isEmpty()) {
//			log.error("Variable doesn't exist with page id =%s ", pageId);
//			throw new EntityNotFoundException(String.format("Variable doesn't exist with page id =%s ", pageId));
//		}
		return new ResponseEntity<>(foundVariable, HttpStatus.OK);
	}

	@PutMapping(value = "/{id}")
	public ResponseEntity<UpdateVariableOutput> update(@PathVariable String id,
			@RequestBody @Valid UpdateVariableInput input) {
		VariableCreationOutput foundVariable = variableService.foundVariableByPageId(input.getPageId(),input.getVariableName());
		if(foundVariable !=null) {
			VariableCreationOutput output = variableService.foundByVariableIdAndVariableName(Integer.parseInt(id),input.getVariableName());
			if(output==null) {
				log.error("variable name already exist for page =%s", input.getVariableName());
				throw new EntityExistsException(
						String.format("variable name already exist for page =%s ", input.getVariableName()));
			}
		}
		return new ResponseEntity<>(variableService.update(Integer.parseInt(id), input), HttpStatus.OK);
	}

}
