package onoark.javaagent.bootstrao.util;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;


public class OAFileVisitor extends SimpleFileVisitor<Path> {
	//@NotNull
	public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
		if (file.toString().endsWith(".java")) {
			FullFileNameToRelativePathMap.add(file);
		}

		return FileVisitResult.CONTINUE;
	}

	//@NotNull
	public FileVisitResult visitFileFailed(Path file, IOException exc) {
		PrintStream var10000 = System.err;
		String var10001 = String.valueOf(file);
		var10000.println("Could not access file: " + var10001 + " due to " + exc.getMessage());
		return FileVisitResult.CONTINUE;
	}
}
