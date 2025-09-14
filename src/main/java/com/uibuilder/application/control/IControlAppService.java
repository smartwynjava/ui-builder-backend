package com.uibuilder.application.control;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.ResponseEntity;

import com.uibuilder.application.control.dto.ControlCreationInput;
import com.uibuilder.application.control.dto.ControlCreationOutput;
import com.uibuilder.application.control.dto.ControlDetailsOutput;
import com.uibuilder.application.control.dto.UpdateControlInput;
import com.uibuilder.application.control.dto.UpdateControlOutput;

public interface IControlAppService {

	ControlCreationOutput getControlByPageId(Integer pageId);

	ControlCreationOutput create(ControlCreationInput control);

	ControlCreationOutput findByControlId(int controlId);

	void delete(int controlId);

	List<ControlDetailsOutput> getControlDetailsByPageId(int pageId);

	UpdateControlOutput update(int controlId, @Valid UpdateControlInput controlInput);

	List<ControlDetailsOutput> getControlDetailsByProjectId(int projectId);

	ControlCreationOutput updateControlDesc(Integer id, ControlCreationInput controlInput);

}
