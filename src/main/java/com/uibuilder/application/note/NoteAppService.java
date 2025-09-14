package com.uibuilder.application.note;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.uibuilder.application.note.dto.NoteCreationInput;
import com.uibuilder.application.note.dto.NoteCreationOutput;
import com.uibuilder.application.note.dto.NoteDetailOutput;
import com.uibuilder.domain.model.NoteEntity;
import com.uibuilder.domain.note.INoteManager;

@Service
public class NoteAppService implements INoteAppService {

	@Autowired
	INoteManager noteManager;

	@Autowired
	ModelMapper mapper;

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public NoteCreationOutput foundNoteByPageIdAndName(Integer pageId, String note) {
		NoteEntity foundNote = noteManager.foundNoteByPageIdAndName(pageId, note);
		if (foundNote == null) {
			return null;
		} else {
			return mapper.map(foundNote, NoteCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public NoteCreationOutput create(NoteCreationInput noteCreationInput) {
		NoteEntity note = mapper.map(noteCreationInput, NoteEntity.class);
		note.setId(null);
		note.setCreatedAt(LocalDateTime.now());
		NoteEntity entity = noteManager.create(note);
		return mapper.map(entity, NoteCreationOutput.class);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public NoteCreationOutput findById(int noteId) {
		NoteEntity note = noteManager.findById(noteId);
		if (note == null) {
			return null;
		} else {
			return mapper.map(note, NoteCreationOutput.class);
		}

	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int noteId) {
		NoteEntity note = noteManager.findById(noteId);
		noteManager.delete(note);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<NoteDetailOutput> getNoteByPageId(int pageId) {
		List<NoteEntity> getNoteList = noteManager.getNoteByPageId(pageId);
		List<NoteDetailOutput> output = new ArrayList<>();
		if (getNoteList.isEmpty()) {
			return output;
		} else {

			getNoteList.forEach(note -> {
				NoteDetailOutput noteOutput = new NoteDetailOutput();
				noteOutput.setNoteId(note.getId());
				noteOutput.setNotes(note.getNotes());
				noteOutput.setPageId(note.getPage().getId());
				noteOutput.setPageName(note.getPage().getName());
				noteOutput.setClientName(note.getPage().getProject().getClient().getName());
				noteOutput.setCreatedAt(note.getCreatedAt());
				noteOutput.setModifiedAt(note.getModifiedAt());
				output.add(noteOutput);
			});
			Collections.sort(output);
			Collections.reverse(output);
			return output;
		}
	}
}
