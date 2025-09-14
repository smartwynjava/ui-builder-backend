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

import com.uibuilder.application.project.IProjectAppService;
import com.uibuilder.application.project.dto.ProjectCreationInput;
import com.uibuilder.application.project.dto.ProjectCreationOutput;
import com.uibuilder.application.project.dto.ProjectDetailsOutput;
import com.uibuilder.application.project.dto.UpdateProjectInput;
import com.uibuilder.application.project.dto.UpdateProjectOutput;

@RestController
@RequestMapping("project")
public class ProjectController {

	@Autowired
	IProjectAppService projectService;

	private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

	@PostMapping
	public ResponseEntity<ProjectCreationOutput> create(@RequestBody ProjectCreationInput project) {
		ProjectCreationOutput foundProject = projectService.foundProjectByClientIDAndName(project.getClientID(),
				project.getName());
		if (foundProject != null) {
			log.error("project name already exist =%s", project.getName());
			throw new EntityExistsException(String.format("project name already exist =%s ", project.getName()));
		}
		ProjectCreationOutput output = projectService.create(project);
		return new ResponseEntity<>(output, HttpStatus.OK);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		ProjectCreationOutput output = projectService.findByProjectId(Integer.parseInt(id));
		if (output == null) {
			log.error("Project doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Project doesn't exist with a id =%s ", id));
		}
		projectService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}

	@GetMapping("/{clientId}")
	public ResponseEntity<List<ProjectDetailsOutput>> getProjectListByClientId(@PathVariable String clientId) {
		List<ProjectDetailsOutput> getProjectList = projectService.getProjectByClientId(Integer.parseInt(clientId));
		if (getProjectList.isEmpty()) {
			log.error("Project doesn't exist with client id =%s ", clientId);
			throw new EntityNotFoundException(String.format("Project doesn't exist with client id =%s ", clientId));
		}
		return new ResponseEntity<>(getProjectList, HttpStatus.OK);
	}

	@GetMapping("/details/{id}")
	public ResponseEntity<ProjectCreationOutput> getProjectDetailByProjectId(@PathVariable String id) {
		ProjectCreationOutput output = projectService.findByProjectId(Integer.parseInt(id));
		if (output == null) {
			log.error("Project doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Project doesn't exist with a id =%s ", id));
		}
		return new ResponseEntity<>(output, HttpStatus.OK);
	}

	@PutMapping(value = "/{id}")
	public ResponseEntity<UpdateProjectOutput> update(@PathVariable String id,
			@RequestBody @Valid UpdateProjectInput project) {
		ProjectCreationOutput foundProject = projectService.foundProjectByClientIDAndName(project.getClientId(),
				project.getName());
		if (foundProject != null) {
			UpdateProjectOutput foundByIdAndName = projectService.foundByIdAndName(Integer.parseInt(id),
					project.getName());
			if (foundByIdAndName == null) {
				log.error("project name already exist =%s", project.getName());
				throw new EntityExistsException(String.format("project name already exist =%s ", project.getName()));
			}
		}
		return new ResponseEntity<>(projectService.update(Integer.parseInt(id), project), HttpStatus.OK);
	}
}
