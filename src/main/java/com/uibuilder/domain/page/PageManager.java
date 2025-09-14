package com.uibuilder.domain.page;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.uibuilder.domain.irepository.IPageRepository;
import com.uibuilder.domain.model.PageEntity;

@Repository
public class PageManager implements IPageManager {

	@Autowired
	IPageRepository pageRepo;

	@Override
	public PageEntity foundPageByProjectIdAndName(Integer projectId, String name) {
		Optional<PageEntity> foundPage = pageRepo.findByProjectIdAndName(projectId, name);
		if (foundPage.isPresent()) {
			PageEntity page = foundPage.get();
			return page;
		} else {
			return null;
		}
	}

	@Override
	public PageEntity create(PageEntity page) {
		return pageRepo.save(page);
	}

	@Override
	public PageEntity findByPageId(int pageId) {
		Optional<PageEntity> pageDetailsById = pageRepo.findById(pageId);
		if (pageDetailsById.isPresent()) {
			PageEntity getExistingPage = pageDetailsById.get();
			return getExistingPage;
		} else {
			return null;
		}
	}

	@Override
	public void delete(PageEntity page) {
		pageRepo.delete(page);
	}

	@Override
	public List<PageEntity> getPageListByProjectId(int projectId) {
		return pageRepo.findByProjectId(projectId);
	}

	@Override
	public PageEntity update(PageEntity page) {
		return pageRepo.save(page);
	}

	@Override
	public Optional<PageEntity> findScriptString(String pageId) {
		return pageRepo.findById(Integer.parseInt(pageId));		
	}

	@Override
	public Optional<PageEntity> findCssString(String pageId) {
		return pageRepo.findById(Integer.parseInt(pageId));
	}

	@Override
	public Optional<PageEntity> findMarkupString(String pageId) {
		return pageRepo.findById(Integer.parseInt(pageId));
	}

}
