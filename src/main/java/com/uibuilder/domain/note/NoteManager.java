package com.uibuilder.domain.note;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.INoteRepository;
import com.uibuilder.domain.model.NoteEntity;

@Repository
public class NoteManager implements INoteManager {

	@Autowired
	INoteRepository noteRepo;

	@Override
	public NoteEntity foundNoteByPageIdAndName(Integer pageId, String note) {
		Optional<NoteEntity> foundNote = noteRepo.findByPageIdAndNotes(pageId, note);
		if (foundNote.isPresent()) {
			NoteEntity noteEntity = foundNote.get();
			return noteEntity;
		} else {
			return null;
		}
	}

	@Override
	public NoteEntity create(NoteEntity note) {
		return noteRepo.save(note);
	}

	@Override
	public NoteEntity findById(int noteId) {
		Optional<NoteEntity> noteDetailsById = noteRepo.findById(noteId);
		if (noteDetailsById.isPresent()) {
			NoteEntity getExistingNote = noteDetailsById.get();
			return getExistingNote;
		} else {
			return null;
		}
	}

	@Override
	public void delete(NoteEntity note) {
		noteRepo.delete(note);

	}

	@Override
	public List<NoteEntity> getNoteByPageId(int pageId) {
		return noteRepo.findByPageId(pageId);
	}

}
