package com.uibuilder.domain.model;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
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

import lombok.Data;

@Data
@Entity
@Table(name = "project_master")
public class ProjectEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String name;

	private String description;

	private String directoryPath;
	
	private LocalDateTime createdAt;

	private LocalDateTime modifiedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "clientId", nullable = false)
	private ClientEntity client;

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "project")
	private List<PageEntity> page;

	@OneToOne(mappedBy = "page", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
	private ControlEntity control;
	
}
