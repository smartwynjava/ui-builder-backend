package com.uibuilder.application.page;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Stack;
import java.util.regex.Pattern;

import static com.uibuilder.util.FileHelper.writeFile;
import static com.uibuilder.util.FileHelper.deleteFile;

import javax.validation.Valid;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.configurationprocessor.json.JSONException;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import com.google.common.io.Files;
import com.uibuilder.application.page.dto.PageContent;
import com.uibuilder.application.page.dto.PageCreationInput;
import com.uibuilder.application.page.dto.PageCreationOutput;
import com.uibuilder.application.page.dto.PageDetailOutput;
import com.uibuilder.application.page.dto.PublishPageAndCreateFilesDto;
import com.uibuilder.application.page.dto.UpdatePageInput;
import com.uibuilder.application.page.dto.UpdatePageOutput;
import com.uibuilder.domain.control.IControlManager;
import com.uibuilder.domain.model.PageEntity;
import com.uibuilder.domain.model.Response;
import com.uibuilder.domain.page.IPageManager;
import com.uibuilder.domain.project.IProjectManager;
import com.uibuilder.util.CmdHelper;
import com.uibuilder.util.ReadMethodsResponse;
import com.uibuilder.util.SaveCssRequestDto;
import com.uibuilder.util.SaveMarkupRequestDto;

@Service
public class PageAppService implements IPageAppService {

	@Autowired
	IProjectManager projectManager;

	@Autowired
	IPageManager pageManager;

	@Autowired
	IControlManager controlManager;

	@Autowired
	ModelMapper mapper;
	
	@Autowired
	CmdHelper cmdHelper;

//	@Value("${ProjectFolder.url}")
//	private String projectFolderUrl;

	@Value("${AngularProjectFolder.url}")
	private String angularProjectFolderUrl;

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public PageCreationOutput foundPageByProjectIDAndName(Integer projectId, String name) {
		PageEntity foundPage = pageManager.foundPageByProjectIdAndName(projectId, name);
		if (foundPage == null) {
			return null;
		} else {
			return mapper.map(foundPage, PageCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public PageCreationOutput create(PageCreationInput pageCreationInput) {
		PageEntity page = mapper.map(pageCreationInput, PageEntity.class);
		page.setId(null);
		page.setCreatedAt(LocalDateTime.now());
		PageEntity entity = pageManager.create(page);

//		ProjectEntity existingProject = projectManager.findByProjectId(pageCreationInput.getProjectId());
//		
//		String appFolderPath = projectFolderUrl+File.separator+existingProject.getClient().getId()+"-"+existingProject.getClient().getName()+File.separator+existingProject.getName()+File.separator+ "src" + File.separator + "app";
//		
//		String componentName = camelCaseToKebabCase(entity.getName());
//
//		boolean checkPageDir = new File(appFolderPath+File.separator+componentName).exists();
//		
//		if (!checkPageDir) {
//			
//			boolean checkComponentDir = new File(appFolderPath+File.separator+componentName).mkdir();
//
//			if (checkComponentDir) {
//
//				File componentHtmlFile = new File(appFolderPath+File.separator+componentName + File.separator + componentName+".component.html");
//				File componentStyleFile = new File(appFolderPath+File.separator+componentName + File.separator + componentName+".component.scss");
//				File componentTypeScriptFile = new File(appFolderPath+File.separator+componentName + File.separator + componentName+".component.ts");
//				
//				try {
//					componentHtmlFile.createNewFile();
//					componentStyleFile.createNewFile();
//					componentTypeScriptFile.createNewFile();
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			}
//		}
		return mapper.map(entity, PageCreationOutput.class);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public PageCreationOutput findByPageId(int pageId) {
		PageEntity page = pageManager.findByPageId(pageId);
		if (page == null) {
			return null;
		} else {
			return mapper.map(page, PageCreationOutput.class);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public void delete(int pageId) {
		PageEntity page = pageManager.findByPageId(pageId);
		pageManager.delete(page);
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public List<PageDetailOutput> getPageListByProjectId(int projectId) {
		List<PageEntity> getPageList = pageManager.getPageListByProjectId(projectId);
		List<PageDetailOutput> output = new ArrayList<>();
		if (getPageList == null) {
			return output;
		} else {
			getPageList.forEach(page -> {
				PageDetailOutput pageOutput = new PageDetailOutput();
				pageOutput.setId(page.getId());
				pageOutput.setPageName(page.getName());
				pageOutput.setPageLayout(page.getPageLayout());
				pageOutput.setProjectId(page.getProject().getId());
				pageOutput.setProjectName(page.getProject().getName());
				pageOutput.setCreatedAt(page.getCreatedAt());
				pageOutput.setModifiedAt(page.getModifiedAt());
				pageOutput.setPageOrForm(page.getPageOrForm());
				output.add(pageOutput);
			});
			Collections.sort(output);
			Collections.reverse(output);
			return output;
		}
	}

	@Transactional(propagation = Propagation.REQUIRED)
	public UpdatePageOutput update(int pageId, @Valid UpdatePageInput pageInput) {
		PageEntity page = mapper.map(pageInput, PageEntity.class);
		PageEntity existingPage = pageManager.findByPageId(pageId);
		page.setId(pageId);
		page.setCreatedAt(existingPage.getCreatedAt());
		page.setModifiedAt(LocalDateTime.now());
		PageEntity updatedPage = pageManager.update(page);
		return mapper.map(updatedPage, UpdatePageOutput.class);
	}

	// Convert String from camelCase to kebab-case
//	public String camelCaseToKebabCase(String name) {
//		String[] splittedNames = StringUtils.splitByCharacterTypeCamelCase(name);
//		splittedNames[0] = StringUtils.lowerCase(splittedNames[0]);
//
//		for (int i = 0; i < splittedNames.length; i++) {
//			splittedNames[i] = StringUtils.lowerCase(splittedNames[i]);
//		}
//		return StringUtils.join(splittedNames, "-");
//	}

	@Override
	public void writeContentInFile(PageContent pageContent) {

		updateAppModule(pageContent.getDestPath(), pageContent.getComponentName());

		updateAppRouting(pageContent.getDestPath(), pageContent.getComponentName());

	}

	public StringBuilder addImports(String component) {
		StringBuilder builder = new StringBuilder();
		String moduleName = camelCaseToKebabCase(component);
		builder.append("import {" + component + "Component } from './" + moduleName + "/" + moduleName + ".component';"
				+ "\n");
		return builder;
	}

	// Convert String from camelCase to kebab-case
	public String camelCaseToKebabCase(String name) {
		String[] splittedNames = StringUtils.splitByCharacterTypeCamelCase(name);
		splittedNames[0] = StringUtils.lowerCase(splittedNames[0]);

		for (int i = 0; i < splittedNames.length; i++) {
			splittedNames[i] = StringUtils.lowerCase(splittedNames[i]);
		}
		return StringUtils.join(splittedNames, "-");
	}

	@Override
	public Map<String, Object> publishHtmlCssTs(List<PublishPageAndCreateFilesDto> arrayOfObject, String path) {

		for (PublishPageAndCreateFilesDto singleObject : arrayOfObject) {

			String camelCaseToKebabCase = camelCaseToKebabCase(removeSpaces(singleObject.getPageName()));

			final File TEMP_DIRECTORY = new File(path + "/src/app/");

			File newDirectory = new File(TEMP_DIRECTORY, camelCaseToKebabCase);

			boolean exists = newDirectory.exists();
			boolean mkdir = false;

			if (!exists) {
				mkdir = newDirectory.mkdir();
				exists = true;
			}
			final File htmlFileCheck = new File(newDirectory, camelCaseToKebabCase + ".component.html");
			final File cssFileCheck = new File(newDirectory, camelCaseToKebabCase + ".component.css");
			final File scriptFileCheck = new File(newDirectory, camelCaseToKebabCase + ".component.ts");

			try {
				if (exists && !htmlFileCheck.exists()) {

					Files.touch(htmlFileCheck);
					filewriter(htmlFileCheck.toString(), singleObject.getHtml());
				} else if (exists && htmlFileCheck.exists()) {
					filewriter(htmlFileCheck.toString(), singleObject.getHtml());
				}
				if (exists && !cssFileCheck.exists()) {

					Files.touch(cssFileCheck);
					filewriter(cssFileCheck.toString(), singleObject.getCss());
				} else if (exists && cssFileCheck.exists()) {
					filewriter(cssFileCheck.toString(), singleObject.getCss());
				}
				if (exists && !scriptFileCheck.exists()) {

					Files.touch(scriptFileCheck);
					filewriter(scriptFileCheck.toString(), singleObject.getScript());
				} else if (exists && scriptFileCheck.exists()) {
					filewriter(scriptFileCheck.toString(), singleObject.getScript());
				}
			} catch (Exception e) {
				e.printStackTrace();
			}

			updateAppModule(TEMP_DIRECTORY.toString(), removeSpaces(singleObject.getPageName()));
			updateAppRouting(TEMP_DIRECTORY.toString(), removeSpaces(singleObject.getPageName()));

		}
		Map<String, Object> result = new HashMap<>();
		result.put("status", "ok");
		return result;
	}

	private Boolean filewriter(String filePath, String content) {
		try {
			FileWriter fw = new FileWriter(filePath);
			fw.write(content);
			fw.close();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public void updateAppModule(String destPath, String component) {
		String data = " ";
		try {
			data = FileUtils.readFileToString(new File(destPath + "/app.module.ts"), "UTF8");
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		if (!data.contains(component)) {
			StringBuilder sourceBuilder = new StringBuilder();
			sourceBuilder.setLength(0);
			String newComponent = removeSpaces(component);
			System.out.println("cvasvvvasv " + newComponent);
			sourceBuilder.append("\n\t\t" + newComponent + "Component,");
			try {
//			data = FileUtils.readFileToString(new File(destPath + "/app.module.ts"), "UTF8");
				StringBuilder builder = addImports(component);
				if (!component.contentEquals(data))
					builder.append(data);
				int index = builder.lastIndexOf("declarations");
				index = builder.indexOf("[", index);
				builder.insert(index + 1, sourceBuilder.toString());
				File fileName = new File(destPath + "/app.module.ts");
				try (PrintWriter writer = new PrintWriter(fileName)) {
					writer.println(builder.toString());
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void updateAppRouting(String destPath, String component) {
		String data = " ";
		try {
			data = FileUtils.readFileToString(new File(destPath + "/app-routing.module.ts"), "UTF8");
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		if (!data.contains(component)) {
			StringBuilder sourceBuilder = new StringBuilder();
			String route;
			String newComponent = removeSpaces(component);
			route = "\n\t" + " { path: '" + newComponent.toLowerCase() + "', component: " + newComponent
					+ "Component }\n";
			sourceBuilder.append(route);

			try {
//			data = FileUtils.readFileToString(new File(destPath + "/app-routing.module.ts"), "UTF8");
				StringBuilder builder = addImports(component);
				builder.append(data);
				int index = builder.lastIndexOf("= [");
				builder.insert(index + 3, sourceBuilder.toString());
				File fileName = new File(destPath + "/app-routing.module.ts");
				try (PrintWriter writer = new PrintWriter(fileName)) {
					writer.println(builder.toString());
				} catch (FileNotFoundException e) {
					e.printStackTrace();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public String removeSpaces(String name) {
		String str = "";
		// Call the replaceAll() method
		str = name.replaceAll("\\s", "");
		System.out.println(str);
		return str;

	}

	@Value("${ts-parser.path}")
	private String tsParserPath;
	@Override
	public String returnMethodNames(String functionString) {
//		String str = "Func1() {alsmglsdkmlbmdgbsd} Func2(x,y,z) {return y;} Func3(x:int, y:Boolean){}  ";
//		StringBuilder sb = new StringBuilder(str);
		
	    String file = String.format("%s/tmp_files/tmp_%s.ts", tsParserPath, new Date().getTime());
	    writeFile.accept(functionString, file);
	    String command = String.format("node %s/ts-parser.js %s", tsParserPath, file);
	    Path currentRelativePath = Paths.get("");
	    String s = currentRelativePath.toAbsolutePath().toString();
	    String fileInfo = cmdHelper.runProcess(command, s);
	    deleteFile(file);
    	return fileInfo;
		
		

//		int start = 0;
//		int end = 0;
//		int minus = 0;
//		String str = "";
//		StringBuilder sb = null;
//
//		if (forWhichApi.equals("ServiceFileMethod")) {
//			String[] split = functionString.split("@Injectable()");
//
//			for (int i = 0; i < split[1].length(); i++) {
//				if (split[1].charAt(i) == '{') {
//					str = split[1].substring(i + 1);
//					sb = new StringBuilder(str);
//					System.out.println("original string: " + sb);
//					break;
//				}
//			}
//		} else {
//			str = functionString;
//			sb = new StringBuilder(functionString);
//			System.out.println("original string: " + sb);
//
//		}
//
//		List<String> sepratedFunctions = new ArrayList<>();
//		for (int i = 0; i < str.length(); i++) {
//
//			if (str.charAt(i) == '{') {
//				System.out.println(">>>index {=" + i);
//				start = i;
//			}
//			if (str.charAt(i) == '}') {
//				System.out.println("index }=" + i + "<<<");
//				end = i;
//			}
//			if (start != 0 && end != 0) {
//				sb.replace(start - minus, end - minus + 1, "@");
//				minus += end - start;
//				start = 0;
//				end = 0;
//			}
//		}
////		System.out.println(sb);
//		String[] split = sb.toString().split("@");
////		System.out.println("\n"+split[0]+"\n"+split[1]+"\n"+split[2]);
//
//		for (int j = 0; j < split.length; j++) {
////			String functioSignature=split[j];
//
////			System.out.println(functioSignature+"5555555");
//			for (int k = 0; k < split[j].length(); k++) {
//				if (split[j].charAt(k) == '(') {
//					sepratedFunctions.add(split[j].substring(0, k));
//				}
//			}
//		}
//		return sepratedFunctions;

//		System.out.println(">>>>>>>"+sepratedFunctions);

	}

	public Set<ReadMethodsResponse> searchMethodsInServiceClass(String serviceFile, String filePath) {
		Set<ReadMethodsResponse> set = new LinkedHashSet<>();
		String str = "";
		
		

		StringBuilder sb = new StringBuilder();

		String[] split = serviceFile.split("export class");

		int closeCurlyBraces = 0;

		boolean containExtends = split[1].contains("extends");
		int classStartCurlyBracesIndex = 0;

		for (int i = 0; i < split[1].length(); i++) {
			if (split[1].charAt(i) == '{') {
				str = split[1].substring(i + 1);
				classStartCurlyBracesIndex = i;
				sb = new StringBuilder(str);
				System.out.println("original string: " + sb);
				break;
			}
		}
		str = sb.toString();
		System.out.println("++++==========" + str);
		Stack<String> stack = new Stack<>();
		Pattern pattern = Pattern.compile("^[_A-z0-9]*((-|\\s)*[_A-z0-9])*$");// checks for special char
		Pattern parenthesisCloseToCurlyOpenRegex = Pattern.compile("([a-z]*)+([A-Z]*)([A-Z0-9][a-z0-9]+)?");
//		Pattern pattern = Pattern.compile("([0-9]+)(.[^\\d]*?)([0-9]+)");

		for (int i = 0; i < str.length(); ++i) {
			if (str.charAt(i) == '{') {
				stack.push("{ index-" + i);
//				break;
			} else if (!stack.isEmpty() && str.charAt(i) == '}') {
				closeCurlyBraces = i;
				if (stack.size() == 1) {
					System.out.println(">>>>" + stack);
					int parenthesisIndex = 0;
					int parenthesisIndexClose = 0;
					int firstWhiteSpaceBeforeParenthesis = 0;
					String[] split2 = stack.firstElement().split("-");
					outerLoop: for (int j = Integer.parseInt(split2[1]); j > 0; j--) {

						if (str.charAt(j) == ')') {
//							String parenthesisCloseToCurlyOpen = str.substring(j, Integer.parseInt(split2[1]));
							parenthesisIndexClose = j;
						}

						if (str.charAt(j) == '(') {

							parenthesisIndex = j;
							break;
						}
					}
					for (int k = parenthesisIndex; k > 0; k--) {
						if (str.charAt(k) == ' ' || str.charAt(k) == '\t') {
							firstWhiteSpaceBeforeParenthesis = k;
							break;
						}
					}
					System.out.println(parenthesisIndex + "\n" + firstWhiteSpaceBeforeParenthesis);
					String parenthesisCloseToCurlyOpen = str.substring(parenthesisIndexClose + 1,
							Integer.parseInt(split2[1]));

					if (!parenthesisCloseToCurlyOpen.trim().contains(";")) {

						ReadMethodsResponse readMethodsResponse = new ReadMethodsResponse();

						List<Map<String, String>> paramList = new ArrayList<>();

						String methodParameters = str.substring(parenthesisIndex + 1, parenthesisIndexClose);
						System.out.println("$$$$$$$$$$$*********+++++++++++========" + methodParameters);

						String[] singleParameter = methodParameters.split(",");

						String methodName = str.substring(firstWhiteSpaceBeforeParenthesis, parenthesisIndex).trim();

						if (str.charAt(closeCurlyBraces + 1) != ')' && pattern.matcher(methodName).matches()
								&& !methodName.equals("constructor") && !methodName.equals("")) {

							for (String param : singleParameter) {
								if (!param.isEmpty()) {
									Map<String, String> parameterMap = new HashMap<>();
									if (!param.contains(":")) {
										parameterMap.put("parameterType", "any");
										parameterMap.put("parameterName", param);
									} else {
										parameterMap.put("parameterType", param.split(":")[1]);
										parameterMap.put("parameterName", param.split(":")[0]);
									}
									paramList.add(parameterMap);
								}
							}
							readMethodsResponse.setMethodName(methodName);
							readMethodsResponse.setParameter(paramList);
							set.add(readMethodsResponse);
						}
					}
				}
				stack.pop();
			}
//			System.out.println(stack);
		}

		if (containExtends) {
			System.out.println("true>>>true>>>true>>>");
			int indexOfExtends = split[1].indexOf("extends");
			String baseProjectPath = filePath.split("src")[0];
			Set<Map<String, Object>> allServiceFiles = getServiceFile(baseProjectPath).getData();
			System.out.println("!!!!!!!!!!!!!!!!!!" + allServiceFiles);

			if (indexOfExtends > 0) {
				String derivedFilePath = " not found";
				String extendedClass = split[1].substring(indexOfExtends + 7, classStartCurlyBracesIndex).split("<")[0]
						.trim();
				System.out.println("####extendedClass: " + extendedClass + "####");
				;
				for (Map<String, Object> map : allServiceFiles) {
					if (map.get("fileName").equals(extendedClass)) {
						derivedFilePath = map.get("filePath").toString();
						break;
					}
				}
				System.out.println(derivedFilePath);
				Set<ReadMethodsResponse> data = getMethodsFromServiceFile(derivedFilePath).getData();
				for (ReadMethodsResponse name : data) {
					if (str.charAt(closeCurlyBraces + 1) != ')' && pattern.matcher(name.getMethodName()).matches()
							&& !name.equals("constructor") && !name.equals("")) {
						ReadMethodsResponse readMethodsResponse = new ReadMethodsResponse();
						readMethodsResponse.setMethodName(name.getMethodName());
						readMethodsResponse.setParameter(name.getParameter());
						
						set.add(readMethodsResponse);
					}
				}
			}
		}
		return set;
	}

	@Override
	public Response<String> saveScriptString(@RequestParam String pageId, @RequestParam String scriptString) {
		return projectManager.SaveScript(scriptString, pageId);
	}

	@Override
	public Response<String> getScriptString(String pageId) {
		Optional<PageEntity> findScriptString = pageManager.findScriptString(pageId);
		String scriptString = "data not present";
		if (findScriptString.isPresent()) {
			scriptString = findScriptString.get().getScriptString();
		}

		return new Response(HttpStatus.SC_OK, "script fetched successfully", scriptString);
	}

	@Override
	public Response<Set<Map<String, Object>>> getServiceFile(String dirPath) {

		File dir = new File(dirPath);
		Set<Map<String, Object>> searchServiceFile = searchServiceFile(dir, "service.ts");
		return new Response(200, searchServiceFile.size() + " items found successfull", searchServiceFile);
	}

	Set<Map<String, Object>> result = new HashSet<>();

	private Set<Map<String, Object>> searchServiceFile(File file, String fileName) {

		if (file.isDirectory()) {
			System.out.println("Searching directory ... " + file.getAbsoluteFile());

			// do you have permission to read this directory?
			if (file.canRead()) {
				for (File temp : file.listFiles()) {
					if (temp.isDirectory()) {
						searchServiceFile(temp, fileName);
					} else {
						if (temp.getName().toLowerCase().endsWith(fileName) && !temp.getName().toLowerCase().equalsIgnoreCase("generic-api.service.ts")) {
							Map<String, Object> map = new HashMap<>();
							System.err.println(">>>>>>>>>found<<<<<<<<<<");
							map.put("fileName",
									convertFileNameToClassName(temp.getAbsoluteFile().getName().toString()));
							map.put("filePath", temp.getAbsoluteFile().toString());
							result.add(map);
						}
					}
				}
			} else {
				System.out.println(file.getAbsoluteFile() + "Permission Denied");
			}
		} else {
			System.out.println(file.getAbsoluteFile() + " is not a directory!");
		}
		return result;
	}

	@Override
	public Response<Set<ReadMethodsResponse>> getMethodsFromServiceFile(String serviceFileDirectoryPath) {
		File serviceFile = new File(serviceFileDirectoryPath);
		BufferedReader br = null;
		StringBuilder stb = null;
		try {

			br = new BufferedReader(new FileReader(serviceFile));
			String st = "nothing found";
			stb = new StringBuilder();
			stb.append("");
			while ((st = br.readLine()) != null) {
				System.out.println(st);
				stb.append(st);
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		Set<ReadMethodsResponse> searchMethodsInServiceClass = searchMethodsInServiceClass(stb.toString(),
				serviceFileDirectoryPath);
		return new Response(200, searchMethodsInServiceClass.size() + " items found ", searchMethodsInServiceClass);
	}

	public static String convertFileNameToClassName(String fileName) {
		String[] split = fileName.trim().replace('.', '-').split("-");
		StringBuilder stb = new StringBuilder();
		for (int i = 0; i < split.length - 1; i++) {
			String upperCase = split[i].substring(0, 1).toUpperCase();
			String substring = split[i].substring(1);
			stb.append(upperCase);
			stb.append(substring);
		}
		return stb.toString();
	}

	@Override
	public Response<String> saveMarkupCss(SaveCssRequestDto saveMarkupCssRequestDto) {
		return projectManager.SaveMarkupCss(saveMarkupCssRequestDto.getCssString(),
				saveMarkupCssRequestDto.getPageId());
	}

	@Override
	public Response<String> saveMarkup(SaveMarkupRequestDto markupRequestDto) {
		return projectManager.SaveMarkup(markupRequestDto.getMarkupString(), markupRequestDto.getPageId());
	}

	@Override
	public Response<String> getCssString(String pageId) {
		Optional<PageEntity> findScriptString = pageManager.findCssString(pageId);
		String scriptString = "data not present";
		if (findScriptString.isPresent()) {
			scriptString = findScriptString.get().getCss();
		}

		return new Response(HttpStatus.SC_OK, "script fetched successfully", scriptString);
	}

	@Override
	public Response<String> getMarkupString(String pageId) {
		Optional<PageEntity> findScriptString = pageManager.findMarkupString(pageId);
		String scriptString = "data not present";
		if (findScriptString.isPresent()) {
			scriptString = findScriptString.get().getMarkup();
		}

		return new Response(HttpStatus.SC_OK, "script fetched successfully", scriptString);
	}

}
