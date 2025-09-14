package com.uibuilder.domain.control;

import java.util.List;

import com.uibuilder.domain.model.ControlEntity;

public interface IControlManager {

	ControlEntity create(ControlEntity control);

	ControlEntity findByControlId(int controlId);

	void delete(ControlEntity control);

	List<ControlEntity> getControlByPageId(int pageId);

	ControlEntity update(ControlEntity control);

	List<ControlEntity> getControlByProjectId(int projectId);

	
	

}
