package onoark.javaagent.bootstrao.util;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class FullFileNameToRelativePathMap {

	private static final ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();

	private static final String gitProjectRoot = CommonMethods.getGitProjectRoot();

	private static JavaFileInfo extractPackageAndFileName(Path javaFilePath) {

		Objects.requireNonNull(javaFilePath, "File path cannot be null");

		String fileName = javaFilePath.getFileName().toString();
		String pathAsString = javaFilePath.toString();

		String sourceRootMarker = "src" + File.separator + "main" + File.separator + "java";

		int sourceRootIndex = pathAsString.indexOf(sourceRootMarker);
		if (sourceRootIndex == -1) {
			return new JavaFileInfo("", fileName);
		}

		int packagePathStart = sourceRootIndex + sourceRootMarker.length() + 1;
		int packagePathEnd = pathAsString.length() - fileName.length() - 1;

		if (packagePathStart >= packagePathEnd) {
			return new JavaFileInfo("", fileName);
		}

		String packagePath = pathAsString.substring(packagePathStart, packagePathEnd);

		String packageName = packagePath.replace(File.separatorChar, '.');

		return new JavaFileInfo(packageName, fileName);
	}

	public static void add(Path file) {

		if (gitProjectRoot == null) {
			throw new IllegalStateException(
					"Git project root not available. " + "SOURCE_FILES_LOCATIONS cannot be resolved.");
		}

		Path normalizedFile = file.toAbsolutePath().normalize();

		JavaFileInfo fileInfo = extractPackageAndFileName(normalizedFile);
		String key = fileInfo.packageName + "::" + fileInfo.fileName;

		Path basePath = Paths.get(gitProjectRoot);
		String relativePath = basePath.relativize(normalizedFile).toString();

		String existing = map.putIfAbsent(key, relativePath);
		if (existing != null) {
			throw new RuntimeException("Encountered a (packageName, fileName) pair more than once!\n" + "File1 -> "
					+ existing + "\n" + "File2 -> " + relativePath);
		}
	}

	public static String get(String packageName, String fileName) {

		String key = packageName + "::" + fileName;
		String filePathRelToGitRoot = map.get(key);

		if (filePathRelToGitRoot == null) {
			throw new RuntimeException("Source files not specified for " + packageName + "." + fileName + "!\n"
					+ "Please specify source files using SOURCE_FILES_LOCATIONS env variable");
		}

		return filePathRelToGitRoot;
	}

	private static class JavaFileInfo {
		final String packageName;
		final String fileName;

		JavaFileInfo(String packageName, String fileName) {
			this.packageName = packageName;
			this.fileName = fileName;
		}
	}
}
