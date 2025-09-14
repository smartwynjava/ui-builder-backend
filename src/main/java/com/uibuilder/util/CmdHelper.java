package com.uibuilder.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import org.springframework.stereotype.Component;

@Component
public class CmdHelper {

	private static ProcessBuilder builder = null;
	
	public String runProcess(String[] command, String path, Boolean writeOutput) {
    	try {
			if (builder == null)
				builder = new ProcessBuilder();

			File cmdDirectory = new File(path);
			
			builder.command(command);
			builder.directory(cmdDirectory);
			Process process=builder.start(); 
			
			StringBuilder outputValue = new StringBuilder();

			BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
			String line;
			while ((line = br.readLine()) != null) {
				if (writeOutput) {
					System.out.println(line);
				}
				outputValue.append(line);
				outputValue.append("\n");
			}
			int exitCode = 0;
			exitCode = process.waitFor();
			assert exitCode == 0;
			
			return outputValue.toString().trim();
			
		} catch (IOException e) {
			System.out.println("Error while executing command " + e.getMessage());
			throw new InternalError(e);
		} catch (InterruptedException e) {
			System.out.println("Interrupted Exception : " + e.getMessage());
			throw new InternalError(e);
		}

    } 

	private static String getCommand(String command) {
		boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");
		ProcessBuilder builder = new ProcessBuilder();
		if (isWindows) {
			return "cmd.exe /c " + command;
		} else {
			return "sh -c " + command;
		}
	}
	
    public String runProcess(String command, String path) {
        String[] builderCommand = getBuilderCommand(command);
        return runProcess(builderCommand, path, true);
    }
	
    public String[] getBuilderCommand(String command) {
        String[] builderCommand;
        boolean isWindows = System.getProperty("os.name").toLowerCase().startsWith("windows");
        if (isWindows) {
            builderCommand = new String[] { "cmd.exe", "/c", command };
        } else {
            builderCommand = new String[] { "sh", "-c", command };
        }
        return builderCommand;
    }

}