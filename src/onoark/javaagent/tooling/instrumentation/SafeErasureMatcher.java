package onoark.javaagent.tooling.instrumentation;

import java.util.logging.Level;
import java.util.logging.Logger;

import net.bytebuddy.description.type.TypeDefinition;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;

class SafeErasureMatcher<T extends TypeDefinition> extends ElementMatcher.Junction.AbstractBase<T> {
	private static final Logger logger = Logger.getLogger(SafeErasureMatcher.class.getName());
	private final ElementMatcher<TypeDescription> matcher;

	public SafeErasureMatcher(ElementMatcher<TypeDescription> matcher) {
		this.matcher = matcher;
	}

	@Override
	public boolean matches(T target) {
		TypeDescription erasure = SafeErasureMatcher.safeAsErasure(target);
		if (erasure == null) {
			return false;
		}
		return this.matcher.matches(erasure);
	}

	static TypeDescription safeAsErasure(TypeDefinition typeDefinition) {
		try {
			return typeDefinition.asErasure();
		} catch (Throwable e) {
			if (logger.isLoggable(Level.FINE)) {
				logger.log(Level.FINE, "{0} trying to get erasure for target {1}: {2}",
						new Object[] { e.getClass().getSimpleName(),
								StringConstantsUtils.safeTypeDefinitionName(typeDefinition), e.getMessage() });
			}
			return null;
		}
	}

	public String toString() {
		return "safeErasure(" + String.valueOf(this.matcher) + ")";
	}

	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (!(obj instanceof SafeErasureMatcher)) {
			return false;
		}
		SafeErasureMatcher other = (SafeErasureMatcher) obj;
		return this.matcher.equals(other.matcher);
	}

	public int hashCode() {
		return this.matcher.hashCode();
	}

	public ElementMatcher<?> getDelegate() {
		return this.matcher;
	}
}
