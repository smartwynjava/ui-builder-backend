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

import com.uibuilder.application.control.IControlAppService;
import com.uibuilder.application.control.dto.ControlCreationInput;
import com.uibuilder.application.control.dto.ControlCreationOutput;
import com.uibuilder.application.control.dto.ControlDetailsOutput;
import com.uibuilder.application.control.dto.UpdateControlInput;
import com.uibuilder.application.control.dto.UpdateControlOutput;

@RestController
@RequestMapping("control")
public class ControlController {

	@Autowired
	IControlAppService controlService;

	private static final Logger log = LoggerFactory.getLogger(ControlController.class);

	@PostMapping
	public ResponseEntity<ControlCreationOutput> create(@RequestBody ControlCreationInput controlInput) {
		ControlCreationOutput foundControl = controlService.getControlByPageId(controlInput.getPageId());
		if (foundControl != null) {
//			log.error("Control already exist for page =%s", controlInput.getPageId());
//			throw new EntityExistsException(
//					String.format("Control already exist for page =%s ", controlInput.getPageId()));
			ControlCreationOutput output = controlService.updateControlDesc(foundControl.getId(), controlInput);
			return new ResponseEntity<>(output, HttpStatus.OK);
		}else {
			ControlCreationOutput output = controlService.create(controlInput);
			return new ResponseEntity<>(output, HttpStatus.OK);
		}
		
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		ControlCreationOutput output = controlService.findByControlId(Integer.parseInt(id));
		if (output == null) {
			log.error("Control doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Control doesn't exist with a id =%s ", id));
		}
		controlService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}

	@GetMapping("/{pageId}")
	public ResponseEntity<List<ControlDetailsOutput>> getControlByPageId(@PathVariable String pageId) {

		return new ResponseEntity<>(controlService.getControlDetailsByPageId(Integer.parseInt(pageId)), HttpStatus.OK);
//		List<ControlDetailsOutput> foundControl = controlService.getControlDetailsByPageId(Integer.parseInt(pageId));
//		if (foundControl.isEmpty()) {
//			log.error("Control doesn't exist with page id =%s ", pageId);
//			throw new EntityNotFoundException(String.format("Control doesn't exist with page id =%s ", pageId));
//		}
//		return new ResponseEntity<>(foundControl, HttpStatus.OK);
	}

	@PutMapping(value = "/{id}")
	public ResponseEntity<UpdateControlOutput> update(@PathVariable String id,
			@RequestBody @Valid UpdateControlInput input) {
		ControlCreationOutput output = controlService.findByControlId(Integer.parseInt(id));
		if (output == null) {
			log.error("Control doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Control doesn't exist with a id =%s ", id));
		}
		return new ResponseEntity<>(controlService.update(Integer.parseInt(id), input), HttpStatus.OK);
	}

	@GetMapping("details/{projectId}")
	public ResponseEntity<List<ControlDetailsOutput>> getControlByProjectId(@PathVariable String projectId) {
		List<ControlDetailsOutput> foundControl = controlService
				.getControlDetailsByProjectId(Integer.parseInt(projectId));
		if (foundControl.isEmpty()) {
			log.error("Control doesn't exist with project id =%s ", projectId);
			throw new EntityNotFoundException(String.format("Control doesn't exist with project id =%s ", projectId));
		}
		return new ResponseEntity<>(foundControl, HttpStatus.OK);
	}
	
	
}
