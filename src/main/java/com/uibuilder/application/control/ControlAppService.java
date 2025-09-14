package com.uibuilder.application.control;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.uibuilder.application.control.dto.ControlCreationInput;
import com.uibuilder.application.control.dto.ControlCreationOutput;
import com.uibuilder.application.control.dto.ControlDetailsOutput;
import com.uibuilder.application.control.dto.UpdateControlInput;
import com.uibuilder.application.control.dto.UpdateControlOutput;
import com.uibuilder.domain.control.IControlManager;
import com.uibuilder.domain.model.ControlEntity;
import com.uibuilder.domain.model.PageEntity;
import com.uibuilder.domain.model.ProjectEntity;
import com.uibuilder.domain.page.PageManager;
import com.uibuilder.domain.project.ProjectManager;

@Service
public class ControlAppService implements IControlAppService {

	@Autowired
	IControlManager controlManager;

	@Autowired
	ModelMapper mapper;

	@Autowired
	PageManager pageManager;

	@Autowired
	ProjectManager projectManager;

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public ControlCreationOutput getControlByPageId(Integer pageId) {
		List<ControlEntity> control = controlManager.getControlByPageId(pageId);
		if (control.isEmpty()) {
			return null;
		} else {
			ControlCreationOutput creationOutput = new ControlCreationOutput();
			mapper.map(control, creationOutput);
			creationOutput.setId(control.get(0).getId());
			return creationOutput;
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public ControlCreationOutput create(ControlCreationInput controlCreationInput) {
		mapper.getConfiguration().setAmbiguityIgnored(true);
		ControlEntity control = mapper.map(controlCreationInput, ControlEntity.class);
		control.setId(null);
		control.setCreatedAt(LocalDateTime.now());
		ControlEntity entity = controlManager.create(control);
		return mapper.map(entity, ControlCreationOutput.class);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public ControlCreationOutput findByControlId(int controlId) {
		ControlEntity control = controlManager.findByControlId(controlId);
		if (control == null) {
			return null;
		} else {
			return mapper.map(control, ControlCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int controlId) {
		ControlEntity control = controlManager.findByControlId(controlId);
		controlManager.delete(control);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<ControlDetailsOutput> getControlDetailsByPageId(int pageId) {
		List<ControlDetailsOutput> output = new ArrayList<>();
		List<ControlEntity> controlList = controlManager.getControlByPageId(pageId);
		if (controlList == null) {
			return output;
		} else {
			controlList.forEach(control -> {
				ControlDetailsOutput controlOutput = new ControlDetailsOutput();
				controlOutput.setId(control.getId());
				controlOutput.setPageId(control.getPage().getId());
				controlOutput.setPageName(control.getPage().getName());
				controlOutput.setControlDescription(control.getControlDescription());
				controlOutput.setCreatedAt(control.getCreatedAt());
				controlOutput.setModifiedAt(control.getModifiedAt());
				output.add(controlOutput);
			});
			return output;
		}
	}


	@Transactional(propagation = Propagation.REQUIRED)
	public UpdateControlOutput update(int controlId, @Valid UpdateControlInput controlInput) {
		PageEntity findByPageId = pageManager.findByPageId(controlInput.getPageId());
		ProjectEntity findByProjectId = projectManager.findByProjectId(controlInput.getProjectId());

		ControlEntity control = new ControlEntity();
		if (findByPageId != null && findByProjectId != null) {
			control.setId(findByPageId.getControl().getId());
			control.setControlDescription(controlInput.getControlDescription());
			control.setPage(findByPageId);
			control.setProject(findByProjectId);
			control.setModifiedAt(LocalDateTime.now());
		}
		ControlEntity updatedControl = controlManager.update(control);
		return mapper.map(updatedControl, UpdateControlOutput.class);
	}

	@Override
	public List<ControlDetailsOutput> getControlDetailsByProjectId(int projectId) {
		List<ControlDetailsOutput> output = new ArrayList<>();
		List<ControlEntity> controlList = controlManager.getControlByProjectId(projectId);
		if (controlList == null) {
			return output;
		} else {
			controlList.forEach(control -> {
				ControlDetailsOutput controlOutput = new ControlDetailsOutput();
				controlOutput.setId(control.getId());
				controlOutput.setPageId(control.getPage().getId());
				controlOutput.setPageName(control.getPage().getName());
				controlOutput.setProjectId(control.getProject().getId());
				controlOutput.setProjectName(control.getProject().getName());
				if (!control.getControlDescription().isEmpty()) {
					controlOutput.setControlDescription(control.getControlDescription());
				}
				controlOutput.setScript(control.getPage().getScriptString());
				controlOutput.setCreatedAt(control.getCreatedAt());
				controlOutput.setModifiedAt(control.getModifiedAt());
				output.add(controlOutput);
			});
			return output;
		}
	}

	@Override
	public ControlCreationOutput updateControlDesc(Integer id, ControlCreationInput controlInput) {
		PageEntity findByPageId = pageManager.findByPageId(controlInput.getPageId());
		ProjectEntity findByProjectId = projectManager.findByProjectId(controlInput.getProjectId());
		ControlEntity control = new ControlEntity();
		control.setId(id);
		control.setControlDescription(controlInput.getControlDescription());
		control.setPage(findByPageId);
		control.setProject(findByProjectId);
		control.setModifiedAt(LocalDateTime.now());
		ControlEntity updatedControl = controlManager.update(control);
		return mapper.map(updatedControl, ControlCreationOutput.class);
	}
}
