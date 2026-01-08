package onoark.javaagent.bootstrap;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GitInfo {
	public static String getOrFallback(String envVar, String gitCommand) {
		String val = System.getenv(envVar);
		return val != null && !val.isBlank() ? val : runGitCommand(gitCommand);
	}

	private static String runGitCommand(String command) {
		try {
			List<String> commandList = buildCommand(command);
			Process process = (new ProcessBuilder(commandList)).redirectErrorStream(true).start();
			BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

			String var5;
			try {
				String output = reader.readLine();
				process.waitFor();
				var5 = output != null ? output.trim() : "UNKNOWN";
			} catch (Throwable var7) {
				try {
					reader.close();
				} catch (Throwable var6) {
					var7.addSuppressed(var6);
				}

				throw var7;
			}

			reader.close();
			return var5;
		} catch (Exception var8) {
			return "UNKNOWN";
		}
	}

	private static List<String> buildCommand(String command) {
		List<String> commandList = new ArrayList();
		String os = System.getProperty("os.name").toLowerCase();
		if (os.contains("win")) {
			commandList.add("cmd");
			commandList.add("/c");
			commandList.add(command);
		} else {
			commandList.add("sh");
			commandList.add("-c");
			commandList.add(command);
		}

		return commandList;
	}
}
