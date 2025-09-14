package com.uibuilder.domain.control;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.IControlRepository;
import com.uibuilder.domain.model.ControlEntity;

@Repository
public class ControlManager implements IControlManager {

	@Autowired
	IControlRepository controlRepo;

	@Override
	public ControlEntity create(ControlEntity control) {
		return controlRepo.save(control);
	}

	@Override
	public ControlEntity findByControlId(int controlId) {
		Optional<ControlEntity> controlDetailsById = controlRepo.findById(controlId);
		if (controlDetailsById.isPresent()) {
			ControlEntity getExistingControl = controlDetailsById.get();
			return getExistingControl;
		} else {
			return null;
		}
	}

	@Override
	public void delete(ControlEntity control) {
		controlRepo.delete(control);
	}

	@Override
	public List<ControlEntity> getControlByPageId(int pageId) {
		List<ControlEntity> foundControl = controlRepo.findByPageId(pageId);
		return foundControl;
	}

	@Override
	public ControlEntity update(ControlEntity control) {
		return controlRepo.save(control);
	}

	@Override
	public List<ControlEntity> getControlByProjectId(int projectId) {
		List<ControlEntity> foundControl = controlRepo.findByProjectId(projectId);
		return foundControl;
	}

}
