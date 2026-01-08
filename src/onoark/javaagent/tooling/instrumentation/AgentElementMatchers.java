package onoark.javaagent.tooling.instrumentation;

import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;

public final class AgentElementMatchers {
	public static ElementMatcher.Junction<TypeDescription> extendsClass(final ElementMatcher<TypeDescription> matcher) {
		return new ElementMatcher.Junction.AbstractBase<TypeDescription>() {

			@Override
			public boolean matches(TypeDescription target) {
				for (TypeDescription.Generic superClass = target
						.getSuperClass(); superClass != null; superClass = superClass.getSuperClass()) {
					if (!matcher.matches(superClass.asErasure()))
						continue;
					return true;
				}
				return false;
			}

			public String toString() {
				return "extendsClass(" + String.valueOf(matcher) + ")";
			}
		};
	}

	public static ElementMatcher.Junction<TypeDescription> implementsInterface(
			ElementMatcher<TypeDescription> matcher) {
		return new SafeHasSuperTypeMatcher(new SafeErasureMatcher<TypeDescription.Generic>(matcher), true);
	}

	public static ElementMatcher.Junction<TypeDescription> hasSuperType(final ElementMatcher<TypeDescription> matcher) {
		return new ElementMatcher.Junction.AbstractBase<TypeDescription>() {

			@Override
			public boolean matches(TypeDescription target) {
				return matcher.matches(target) || this.matchesSuperTypes(target, matcher);
			}

			private boolean matchesSuperTypes(TypeDescription target, ElementMatcher<TypeDescription> matcher2) {
				for (TypeDescription.Generic superClass = target
						.getSuperClass(); superClass != null; superClass = superClass.getSuperClass()) {
					if (!matcher2.matches(superClass.asErasure()))
						continue;
					return true;
				}
				for (TypeDescription.Generic interfaceType : target.getInterfaces()) {
					if (!matcher2.matches(interfaceType.asErasure()))
						continue;
					return true;
				}
				return false;
			}

			public String toString() {
				return "hasSuperType(" + String.valueOf(matcher) + ")";
			}
		};
	}

	public static <T extends MethodDescription> ElementMatcher.Junction<T> methodIsDeclaredByType(
			final ElementMatcher<? super TypeDescription> matcher) {
		return new ElementMatcher.Junction.AbstractBase<T>() {

			@Override
			public boolean matches(T methodDescription) {
				return matcher.matches(methodDescription.getDeclaringType().asErasure());
			}

			public String toString() {
				return "methodIsDeclaredByType(" + String.valueOf(matcher) + ")";
			}
		};
	}

	public static ElementMatcher.Junction<ClassLoader> hasClassesNamed(final String... classNames) {
		return new ElementMatcher.Junction.AbstractBase<ClassLoader>() {

			@Override
			public boolean matches(ClassLoader classLoader) {
				if (classNames.length == 0) {
					return true;
				}
				for (String className : classNames) {
					try {
						Class.forName(className, false, classLoader);
					} catch (ClassNotFoundException e) {
						return false;
					}
				}
				return true;
			}

			public String toString() {
				return "hasClassesNamed(" + String.join((CharSequence) ", ", classNames) + ")";
			}
		};
	}

	private AgentElementMatchers() {
	}
}
