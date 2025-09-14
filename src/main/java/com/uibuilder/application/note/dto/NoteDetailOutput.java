package com.uibuilder.application.note.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class NoteDetailOutput implements Comparable<NoteDetailOutput>{
	
	private Integer noteId;
	private String notes;
	private Integer pageId;
	private String pageName;
	private String clientName;
	private LocalDateTime createdAt;
	private LocalDateTime modifiedAt;
	
	@Override
	public int compareTo(NoteDetailOutput notetDetailsOutput) {
		if (this.getCreatedAt() == null || notetDetailsOutput.getCreatedAt() == null)
			return 0;
		return this.getCreatedAt().compareTo(notetDetailsOutput.getCreatedAt());
	}

}
