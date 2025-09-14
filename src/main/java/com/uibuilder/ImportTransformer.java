package com.uibuilder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

public class ImportTransformer {
	
	public static void main(String[] args) {
		
		ImportTransformer transformer = new ImportTransformer();
		transformer.updateAppModule("E:\\himanshu-office\\angular-workspace\\pp project", "app");
		
	}
	
    public void updateAppModule(String destPath,String component)
    {
        StringBuilder sourceBuilder=new StringBuilder();
        sourceBuilder.setLength(0);

        sourceBuilder.append("\n\t\t" + component + "Component," );
        String data = " ";
        try {
            data = FileUtils.readFileToString(new File(destPath + "/src/app/app.module.ts"),"UTF8");

            StringBuilder builder = addImports(component);

            builder.append(data);
            int index = builder.lastIndexOf("declarations");
            index = builder.indexOf("[", index);
            builder.insert(index + 1 , sourceBuilder.toString());
            File fileName = new File(destPath + "/src/app/app.module.ts");

            try (PrintWriter writer = new PrintWriter(fileName)) {
                writer.println(builder.toString());
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateAppRouting(String destPath, String component)
    {
        StringBuilder sourceBuilder = new StringBuilder();
        String route;
        route = "\n\t" +" { path: '" + component.toLowerCase() + "', component: " + component  + "Component }\n";
        sourceBuilder.append(route);
        String data = " ";
        
        try {
            data = FileUtils.readFileToString(new File(destPath + "/src/app/app.routing.ts"),"UTF8");

            StringBuilder builder = addImports(component);

            builder.append(data);
            int index = builder.lastIndexOf("{");
            
            builder.insert(index - 1, sourceBuilder.toString());
            File fileName = new File(destPath + "/src/app/app.routing.ts");

            try (PrintWriter writer = new PrintWriter(fileName)) {
                writer.println(builder.toString());
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public  StringBuilder addImports(String component)
    {
        StringBuilder builder=new StringBuilder();
        String moduleName = camelCaseToKebabCase(component);
        builder.append("import {" + component +"Component } from './" + moduleName + "/';" + "\n");
        return builder;
    }
    
  //Convert String from camelCase to kebab-case
  	public String camelCaseToKebabCase(String name)
  	{
  		String[] splittedNames = StringUtils.splitByCharacterTypeCamelCase(name);
  		splittedNames[0] = StringUtils.lowerCase(splittedNames[0]);

  		for (int i = 0; i < splittedNames.length; i++) {
  			splittedNames[i] = StringUtils.lowerCase(splittedNames[i]);
  		}
  		return StringUtils.join(splittedNames, "-");
  	}

}
