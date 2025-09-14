package com.uibuilder.restcontrollers;

import java.util.List;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uibuilder.application.note.INoteAppService;
import com.uibuilder.application.note.dto.NoteCreationInput;
import com.uibuilder.application.note.dto.NoteCreationOutput;
import com.uibuilder.application.note.dto.NoteDetailOutput;

@RestController
@RequestMapping("note")
public class NoteController {
	
	@Autowired
	INoteAppService noteService;
	
	private static final Logger log = LoggerFactory.getLogger(NoteController.class);
	
	@PostMapping
	public ResponseEntity<NoteCreationOutput> create(@RequestBody NoteCreationInput note) {
		NoteCreationOutput foundControl = noteService.foundNoteByPageIdAndName(note.getPageId(), note.getNotes());
		if (foundControl != null) {
			log.error("note already exist for page =%s ", note.getPageId());
			throw new EntityExistsException(
					String.format("note already exist for page =%s ", note.getPageId()));
		}
		NoteCreationOutput output = noteService.create(note);
		return new ResponseEntity<>(output, HttpStatus.OK);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		NoteCreationOutput output = noteService.findById(Integer.parseInt(id));
		if (output == null) {
			log.error("Note doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Note doesn't exist with a id =%s ", id));
		}
		noteService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}
	
	@GetMapping("/{pageId}")
	public ResponseEntity<List<NoteDetailOutput>> getNotesByPageId(@PathVariable String pageId) {
		List<NoteDetailOutput> getNoteList = noteService.getNoteByPageId(Integer.parseInt(pageId));
		if (getNoteList.isEmpty()) {
			log.error("Notes doesn't exist with page id =%s ", pageId);
			throw new EntityNotFoundException(String.format("Notes doesn't exist with project id =%s ", pageId));
		} else {
			return new ResponseEntity<>(getNoteList, HttpStatus.OK);
		}
	}
}
