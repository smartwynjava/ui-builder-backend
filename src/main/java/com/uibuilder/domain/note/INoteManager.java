package com.uibuilder.domain.note;

import java.util.List;

import com.uibuilder.domain.model.NoteEntity;

public interface INoteManager {

	NoteEntity foundNoteByPageIdAndName(Integer pageId, String note);

	NoteEntity create(NoteEntity note);

	NoteEntity findById(int noteId);

	void delete(NoteEntity note);

	List<NoteEntity> getNoteByPageId(int pageId);

}
