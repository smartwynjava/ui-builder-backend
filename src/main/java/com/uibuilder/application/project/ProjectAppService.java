package com.uibuilder.application.project;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.uibuilder.application.project.dto.ProjectCreationInput;
import com.uibuilder.application.project.dto.ProjectCreationOutput;
import com.uibuilder.application.project.dto.ProjectDetailsOutput;
import com.uibuilder.application.project.dto.UpdateProjectInput;
import com.uibuilder.application.project.dto.UpdateProjectOutput;
import com.uibuilder.domain.client.IClientManager;
import com.uibuilder.domain.model.ClientEntity;
import com.uibuilder.domain.model.ProjectEntity;
import com.uibuilder.domain.project.IProjectManager;

@Service
@Validated
public class ProjectAppService implements IProjectAppService {

	@Autowired
	IProjectManager projectManager;
	
	@Autowired
	IClientManager clientManager;

	@Autowired
	ModelMapper mapper;
	
	@Value("${ProjectFolder.url}")
	private String projectFolderUrl;

	@Transactional(propagation = Propagation.REQUIRED)
	public ProjectCreationOutput create(ProjectCreationInput projectdto) {
		ProjectEntity project = mapper.map(projectdto, ProjectEntity.class);
		project.setId(null);
		project.setCreatedAt(LocalDateTime.now());
		ProjectEntity createdProject = projectManager.create(project);
		
//		ClientEntity existingClient = clientManager.findById(projectdto.getClientID()) ; 
//		
//		String projectDirectoryPath = projectFolderUrl+File.separator+existingClient.getId()+"-"+existingClient.getName();
//		
//		boolean checkProjectDir = new File(projectDirectoryPath+File.separator+projectdto.getName()).exists();
//		
//		if(!checkProjectDir) {
//			boolean createProjectDir = new File(projectDirectoryPath+File.separator+projectdto.getName()).mkdir();
//			if(createProjectDir) {
//				boolean createSourceDir = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src").mkdir();
//				File angularJsonFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"angular.json");
//				File packageJsonFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"package.json");
//				try {
//					angularJsonFile.createNewFile();
//					packageJsonFile.createNewFile();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//				if(createSourceDir) {
//					boolean createAppDir = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app").mkdir();
//					File indexFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"index.html");
//					File mainTypeScriptFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"main.ts");
//					File pollyFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"polyfills.ts");
//					File styleFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"styles.css");
//					File testTypeScriptFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"test.ts");
//					try {
//						indexFile.createNewFile();
//						mainTypeScriptFile.createNewFile();
//						pollyFile.createNewFile();
//						styleFile.createNewFile();
//						testTypeScriptFile.createNewFile();
//					} catch (IOException e) {
//						e.printStackTrace();
//					}
//					if(createAppDir) {
//						File componentFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app.component.ts");
//						File componentCSSFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app.component.css");
//						File componentHTMLFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app.component.html");
//						File componentSpecFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app.component.spec.ts");
//						File componentModuleFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app.module.ts");
//						File componentRoutModuleFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"app"+File.separator+"app-routing.module.ts");
//						
//						try {
//							componentFile.createNewFile();
//							componentCSSFile.createNewFile();
//							componentHTMLFile.createNewFile();
//							componentSpecFile.createNewFile();
//							componentModuleFile.createNewFile();
//							componentRoutModuleFile.createNewFile();
//						} catch (IOException e) {
//							e.printStackTrace();
//						}
//						new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"assets").mkdir();
//						boolean createEnvFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"environments").mkdir();
//						new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"assets").mkdir();
//						
//						if(createEnvFile) {
//							File envProdFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"environments"+File.separator+"environment.prod.ts");
//							File envFile = new File(projectDirectoryPath+File.separator+projectdto.getName()+File.separator+"src"+File.separator+"environments"+File.separator+"environment.ts");
//						
//							try {
//								envProdFile.createNewFile();
//								envFile.createNewFile();
//							} catch (IOException e) {
//								e.printStackTrace();
//							}
//						}
//					}
//				}
//			}
//		}
		return mapper.map(createdProject, ProjectCreationOutput.class);
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int projectId) {
		ProjectEntity existingProject = projectManager.findByProjectId(projectId);
		projectManager.delete(existingProject);

	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public ProjectCreationOutput foundProjectByClientIDAndName(Integer clientId, String name) {
		ProjectEntity foundProject = projectManager.foundProjectByClientIDAndName(clientId, name);
		if (foundProject == null) {
			return null;
		} else {
			return mapper.map(foundProject, ProjectCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public ProjectCreationOutput findByProjectId(int projectId) {
		ProjectEntity getProject = projectManager.findByProjectId(projectId);
		if (getProject == null) {
			return null;
		} else {
			return mapper.map(getProject, ProjectCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<ProjectDetailsOutput> getProjectByClientId(int clientId) {
		List<ProjectEntity> getProjectList = projectManager.findByClientId(clientId);
		List<ProjectDetailsOutput> output = new ArrayList<>();
		if (getProjectList == null) {
			return output;
		} else {

			getProjectList.forEach(project -> {
				ProjectDetailsOutput projectList = new ProjectDetailsOutput();
				projectList.setId(project.getId());
				projectList.setName(project.getName());
				projectList.setDescription(project.getDescription());
				projectList.setClientId(project.getClient().getId());
				projectList.setClientName(project.getClient().getName());
				projectList.setDirectoryPath(project.getDirectoryPath());
				projectList.setCreatedAt(project.getCreatedAt());
				projectList.setModifiedAt(project.getModifiedAt());
				output.add(projectList);
			});
			Collections.sort(output);
			Collections.reverse(output);
			return output;
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateProjectOutput update(int projectId, @Valid UpdateProjectInput projectInput) {
		ProjectEntity project = mapper.map(projectInput, ProjectEntity.class);
		ProjectEntity existingProject = projectManager.findByProjectId(projectId);
		project.setId(projectId);
		project.setCreatedAt(existingProject.getCreatedAt());
		project.setModifiedAt(LocalDateTime.now());
		ProjectEntity updatedProject = projectManager.update(project);
		return mapper.map(updatedProject, UpdateProjectOutput.class);
	}

	@Override
	public UpdateProjectOutput foundByIdAndName(int projectId, String name) {
		ProjectEntity existingProject = projectManager.foundByIdAndName(projectId, name);
		if (existingProject == null) {
			return null;
		} else {
			return mapper.map(existingProject, UpdateProjectOutput.class);
		}
	}

}
