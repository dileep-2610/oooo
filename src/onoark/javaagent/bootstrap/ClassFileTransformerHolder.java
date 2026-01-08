package onoark.javaagent.bootstrap;

import java.lang.instrument.ClassFileTransformer;

public final class ClassFileTransformerHolder {
	private static volatile ClassFileTransformer classFileTransformer;

	public static ClassFileTransformer getClassFileTransformer() {
		return classFileTransformer;
	}

	public static void setClassFileTransformer(ClassFileTransformer transformer) {
		classFileTransformer = transformer;
	}

	private ClassFileTransformerHolder() {
	}
}
