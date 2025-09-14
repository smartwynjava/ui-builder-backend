package com.uibuilder.domain.project;

import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.IPageRepository;
import com.uibuilder.domain.irepository.IProjectRepository;
import com.uibuilder.domain.model.PageEntity;
import com.uibuilder.domain.model.ProjectEntity;
import com.uibuilder.domain.model.Response;

@Repository
public class ProjectManager implements IProjectManager {

	@Autowired
	IProjectRepository projectRepo;
	
	@Autowired
	IPageRepository pageRepository;

	@Override
	public ProjectEntity foundProjectByClientIDAndName(Integer clientId, String name) {
		Optional<ProjectEntity> getProject = projectRepo.findByNameAndClientId(name, clientId);
		if (getProject.isPresent()) {
			ProjectEntity project = getProject.get();
			return project;
		} else {
			return null;
		}
	}

	@Override
	public ProjectEntity create(ProjectEntity project) {
		return projectRepo.save(project);
	}

	@Override
	public ProjectEntity findByProjectId(int projectId) {
		Optional<ProjectEntity> projectDetailsById = projectRepo.findById(projectId);
		if (projectDetailsById.isPresent()) {
			ProjectEntity existingProject = projectDetailsById.get();
			return existingProject;
		} else {
			return null;
		}
	}

	@Override
	public void delete(ProjectEntity existingProject) {
		projectRepo.delete(existingProject);
	}

	@Override
	public List<ProjectEntity> findByClientId(int clientID) {
		return projectRepo.findByClientId(clientID);
	}

	@Override
	public ProjectEntity update(ProjectEntity project) {
		return projectRepo.save(project);
	}

	@Override
	public ProjectEntity foundByIdAndName(int projectId, String name) {
		Optional<ProjectEntity> projectDetail = projectRepo.findByIdAndName(projectId, name);
		if (projectDetail.isPresent()) {
			ProjectEntity project = projectDetail.get();
			return project;
		} else {
			return null;
		}
	}

	@Override
	@Transactional
	public Response<String> SaveScript(String scriptString,String pageId) {
		Optional<PageEntity> findById = pageRepository.findById(Integer.parseInt(pageId));	
		findById.get().setScriptString(scriptString);
		return new Response<>(HttpStatus.SC_OK, "script saved");
		
	}

	@Override
	@Transactional
	public Response<String> SaveMarkupCss(String scriptString, String pageId) {
		Optional<PageEntity> findById = pageRepository.findById(Integer.parseInt(pageId));	
		findById.get().setCss(scriptString);
		return new Response<>(HttpStatus.SC_OK, "css saved");
	}

	@Override
	@Transactional
	public Response<String> SaveMarkup(String markupString, String pageId) {
		Optional<PageEntity> findById = pageRepository.findById(Integer.parseInt(pageId));	
		findById.get().setMarkup(markupString);
		return new Response<>(HttpStatus.SC_OK, "markup saved");
	}

}
