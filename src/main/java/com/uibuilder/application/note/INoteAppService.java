package com.uibuilder.application.note;

import java.util.List;

import com.uibuilder.application.note.dto.NoteCreationInput;
import com.uibuilder.application.note.dto.NoteCreationOutput;
import com.uibuilder.application.note.dto.NoteDetailOutput;

public interface INoteAppService {

	NoteCreationOutput foundNoteByPageIdAndName(Integer pageId, String note);

	NoteCreationOutput create(NoteCreationInput note);

	NoteCreationOutput findById(int noteId);

	void delete(int noteId);

	List<NoteDetailOutput> getNoteByPageId(int pageId);

}
