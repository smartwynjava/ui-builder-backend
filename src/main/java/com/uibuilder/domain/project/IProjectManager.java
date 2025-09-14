package com.uibuilder.domain.project;

import java.util.List;

import com.uibuilder.domain.model.ProjectEntity;
import com.uibuilder.domain.model.Response;

public interface IProjectManager {

	ProjectEntity foundProjectByClientIDAndName(Integer clientId, String name);

	ProjectEntity create(ProjectEntity project);

	ProjectEntity findByProjectId(int projectId);

	void delete(ProjectEntity existingProject);

	List<ProjectEntity> findByClientId(int clientId);

	ProjectEntity update(ProjectEntity project);

	ProjectEntity foundByIdAndName(int projectId, String name);

	Response<String> SaveScript(String scriptString, String pageId);

	Response<String> SaveMarkupCss(String scriptString, String pageId);

	Response<String> SaveMarkup(String markupString, String pageId);

}
