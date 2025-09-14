package com.uibuilder.restcontrollers;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uibuilder.application.page.IPageAppService;
import com.uibuilder.application.page.dto.PageContent;
import com.uibuilder.application.page.dto.PageCreationInput;
import com.uibuilder.application.page.dto.PageCreationOutput;
import com.uibuilder.application.page.dto.PageDetailOutput;
import com.uibuilder.application.page.dto.PublishPageAndCreateFilesDto;
import com.uibuilder.application.page.dto.UpdatePageInput;
import com.uibuilder.application.page.dto.UpdatePageOutput;
import com.uibuilder.domain.model.Response;
import com.uibuilder.util.ReadMethodsResponse;
import com.uibuilder.util.SaveCssRequestDto;
import com.uibuilder.util.SaveMarkupRequestDto;
import com.uibuilder.util.SaveScriptRequestDto;

@RestController
@RequestMapping("/page")
@CrossOrigin
public class PageController {

	@Autowired
	IPageAppService pageService;

	private static final Logger log = LoggerFactory.getLogger(PageController.class);

	@PostMapping
	public ResponseEntity<PageCreationOutput> create(@RequestBody PageCreationInput page) {
		PageCreationOutput foundPage = pageService.foundPageByProjectIDAndName(page.getProjectId(), page.getName());
		if (foundPage != null) {
			log.error("page name already exist for project =%s", page.getName());
			throw new EntityExistsException(String.format("page name already exist for project =%s ", page.getName()));
		}
		PageCreationOutput output = pageService.create(page);
		return new ResponseEntity<>(output, HttpStatus.OK);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable String id) {
		PageCreationOutput output = pageService.findByPageId(Integer.parseInt(id));
		if (output == null) {
			log.error("Page doesn't exist with id =%s ", id);
			throw new EntityNotFoundException(String.format("Page doesn't exist with a id =%s ", id));
		}
		pageService.delete(Integer.parseInt(id));
		return new ResponseEntity<>("removed successfully", HttpStatus.OK);
	}

	@GetMapping("/{projectId}")
	public ResponseEntity<List<PageDetailOutput>> getPageListByProjectId(@PathVariable String projectId) {

		return new ResponseEntity<>(pageService.getPageListByProjectId(Integer.parseInt(projectId)), HttpStatus.OK);
//		List<PageDetailOutput> getPageList = pageService.getPageListByProjectId(Integer.parseInt(projectId));
//		if (getPageList.isEmpty()) {
//			log.error("Page doesn't exist with project id =%s ", projectId);
////			throw new EntityNotFoundException(String.format("Page doesn't exist with project id =%s ", projectId));
//			return new ResponseEntity<>(, HttpStatus.OK);
//		} else {
//			return new ResponseEntity<>(getPageList, HttpStatus.OK);
//		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<UpdatePageOutput> update(@PathVariable String id, @RequestBody @Valid UpdatePageInput page) {
		PageCreationOutput foundPage = pageService.foundPageByProjectIDAndName(page.getProjectId(), page.getName());
		if (foundPage != null) {
			log.error("page name already exist for project =%s", page.getName());
			throw new EntityExistsException(String.format("page name already exist for project =%s ", page.getName()));
		}
		return new ResponseEntity<>(pageService.update(Integer.parseInt(id), page), HttpStatus.OK);
	}
 
	@PostMapping("write-in-file")
	public ResponseEntity<?> writeContentInFile(@RequestBody PageContent pageContent) {
		pageService.writeContentInFile(pageContent);
		return new ResponseEntity<>(HttpStatus.OK);
	}

	@PostMapping("publish-html-css-ts")
	public Map<String, Object> publishHtmlCssTs(@RequestBody List<PublishPageAndCreateFilesDto> arrayOfObject,
			@RequestParam String path) {
		return pageService.publishHtmlCssTs(arrayOfObject, path);
	}
	
	@PostMapping("return-method-names")
	public String returnMethodNames(@RequestBody String functionString) {
		
		return pageService.returnMethodNames(functionString);
	}
	
	@PostMapping("save-script-string")
	public Response<String> saveScriptString(@RequestBody SaveScriptRequestDto scriptDto) {
		return pageService.saveScriptString(scriptDto.getPageId(), scriptDto.getScriptString());
	}
	
	@PostMapping("save-css")
	public Response<String> saveMarkupCss(@RequestBody SaveCssRequestDto SaveMarkupCssRequestDto) {
		return pageService.saveMarkupCss(SaveMarkupCssRequestDto);
	}
	
	@PostMapping("save-markup")
	public Response<String> saveMarkup(@RequestBody SaveMarkupRequestDto MarkupRequestDto) {
		return pageService.saveMarkup(MarkupRequestDto);
	}
	
	@GetMapping("get-script-string")
	public Response<String> getScriptString(@RequestParam String pageId) {
		return pageService.getScriptString(pageId);
	}
	@GetMapping("get-css-string")
	public Response<String> getCssString(@RequestParam String pageId) {
		return pageService.getCssString(pageId);
	}
	@GetMapping("get-markup-string")
	public Response<String> getMarkupString(@RequestParam String pageId) {
		return pageService.getMarkupString(pageId);
	}
	
	@GetMapping("get-service.ts-files")
	public Response<Set<Map<String, Object>>> getServiceFile(String dirPath) {
		return pageService.getServiceFile(dirPath);
	}
	
	@GetMapping("get-methods-from-service-file")
	public Response<Set<ReadMethodsResponse>> getMethodsFromServiceFile(String serviceFileDirectoryPath) {
		return pageService.getMethodsFromServiceFile(serviceFileDirectoryPath);
	}
}

