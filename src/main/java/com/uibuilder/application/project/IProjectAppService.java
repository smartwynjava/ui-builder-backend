package com.uibuilder.application.project;

import java.util.List;

import javax.validation.Valid;

import com.uibuilder.application.project.dto.ProjectCreationInput;
import com.uibuilder.application.project.dto.ProjectCreationOutput;
import com.uibuilder.application.project.dto.ProjectDetailsOutput;
import com.uibuilder.application.project.dto.UpdateProjectInput;
import com.uibuilder.application.project.dto.UpdateProjectOutput;

public interface IProjectAppService {

	ProjectCreationOutput foundProjectByClientIDAndName(Integer clientId,String name);

	ProjectCreationOutput create(ProjectCreationInput project);

	ProjectCreationOutput findByProjectId(int projectId);

	void delete(int projectId);

	UpdateProjectOutput update(int projectId,@Valid UpdateProjectInput project);

	UpdateProjectOutput foundByIdAndName(int projectId, String name);

	List<ProjectDetailsOutput> getProjectByClientId(int clientID);

}
