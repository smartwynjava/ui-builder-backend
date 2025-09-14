package com.uibuilder.application.note.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class NoteCreationOutput {
	
	private Integer noteId;
	private String notes;
	private Integer pageId;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;

}
