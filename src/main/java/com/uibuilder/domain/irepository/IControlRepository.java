package com.uibuilder.domain.irepository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.ControlEntity;

public interface IControlRepository extends JpaRepository<ControlEntity, Integer> {

	List<ControlEntity> findByPageId(Integer pageID);

	List<ControlEntity> findByProjectId(int projectId);

}
