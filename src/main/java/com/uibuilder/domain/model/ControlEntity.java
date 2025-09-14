package com.uibuilder.domain.model;

import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import lombok.Data;

@Data
@Entity
@Table(name = "control_master")
public class ControlEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	private String controlDescription;

	private LocalDateTime createdAt;

	private LocalDateTime modifiedAt;
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "pageId")
	private PageEntity page;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "projectId")
	private ProjectEntity project;

}
