package com.uibuilder.domain.model;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.uibuilder.application.page.enums.PageAndFormEnum;

import lombok.Data;

@Data
@Entity
@Table(name = "page_master")
public class PageEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private String pageLayout;

	private LocalDateTime createdAt;
	
	private PageAndFormEnum pageOrForm;

	private LocalDateTime modifiedAt;

	@Basic
	@Column(name = "script_string", nullable = true, length = 1048576)
	private String scriptString;

	@Basic
	@Column(name = "css", nullable = true, length = 1048576)
	private String css;
	
	@Basic
	@Column(name = "markup", nullable = true, length = 1048576)
	private String markup;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "projectId", nullable = false)
	private ProjectEntity project;

	@OneToMany(mappedBy = "page", cascade = CascadeType.ALL)
	private List<VariableEntity> variable;

	@OneToOne(mappedBy = "page", cascade = CascadeType.ALL)
	private ControlEntity control;

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "page")
	private List<NoteEntity> note;

}
