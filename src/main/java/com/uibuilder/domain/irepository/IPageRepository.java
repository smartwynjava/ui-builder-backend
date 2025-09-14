package com.uibuilder.domain.irepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uibuilder.domain.model.PageEntity;

public interface IPageRepository extends JpaRepository<PageEntity, Integer> {

	List<PageEntity> findByProjectId(int projectId);

	Optional<PageEntity> findByProjectIdAndName(Integer projectId, String name);

}
