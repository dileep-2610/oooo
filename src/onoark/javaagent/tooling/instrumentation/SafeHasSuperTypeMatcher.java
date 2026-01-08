package onoark.javaagent.tooling.instrumentation;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import net.bytebuddy.description.type.TypeDefinition;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import onoark.javaagent.bootstrao.util.StringConstantsUtils;

class SafeHasSuperTypeMatcher extends ElementMatcher.Junction.AbstractBase<TypeDescription> {
	private static final Logger logger = Logger.getLogger(SafeHasSuperTypeMatcher.class.getName());
	private final ElementMatcher<TypeDescription.Generic> matcher;
	private final boolean interfacesOnly;

	public SafeHasSuperTypeMatcher(ElementMatcher<TypeDescription.Generic> matcher, boolean interfacesOnly) {
		this.matcher = matcher;
		this.interfacesOnly = interfacesOnly;
	}

	public boolean matches(TypeDescription target) {
		HashSet<TypeDescription> checkedInterfaces = new HashSet<TypeDescription>(8);
		TypeDefinition typeDefinition = target;
		while (typeDefinition != null) {
			if ((!this.interfacesOnly || typeDefinition.isInterface())
					&& this.matcher.matches(typeDefinition.asGenericType())
					|| this.hasInterface(typeDefinition, checkedInterfaces)) {
				return true;
			}
			typeDefinition = SafeHasSuperTypeMatcher.safeGetSuperClass(typeDefinition);
		}
		return false;
	}

	private boolean hasInterface(TypeDefinition typeDefinition, Set<TypeDescription> checkedInterfaces) {
		for (TypeDefinition interfaceType : SafeHasSuperTypeMatcher.safeGetInterfaces(typeDefinition)) {
			TypeDescription erasure = SafeErasureMatcher.safeAsErasure(interfaceType);
			if (erasure == null || !checkedInterfaces.add(interfaceType.asErasure())
					|| !this.matcher.matches(interfaceType.asGenericType())
							&& !this.hasInterface(interfaceType, checkedInterfaces))
				continue;
			return true;
		}
		return false;
	}

	private static Iterable<TypeDefinition> safeGetInterfaces(TypeDefinition typeDefinition) {
		return new SafeInterfaceIterator(typeDefinition);
	}

	static TypeDefinition safeGetSuperClass(TypeDefinition typeDefinition) {
		try {
			return typeDefinition.getSuperClass();
		} catch (Throwable e) {
			if (logger.isLoggable(Level.FINE)) {
				logger.log(Level.FINE, "{0} trying to get super class for target {1}: {2}",
						new Object[] { e.getClass().getSimpleName(),
								StringConstantsUtils.safeTypeDefinitionName(typeDefinition), e.getMessage() });
			}
			return null;
		}
	}

	public String toString() {
		return "safeHasSuperType(" + String.valueOf(this.matcher) + ")";
	}

	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (!(obj instanceof SafeHasSuperTypeMatcher)) {
			return false;
		}
		SafeHasSuperTypeMatcher other = (SafeHasSuperTypeMatcher) obj;
		return this.matcher.equals(other.matcher);
	}

	public int hashCode() {
		return this.matcher.hashCode();
	}

	public ElementMatcher<?> getDelegate() {
		return this.matcher;
	}

	private static class SafeInterfaceIterator implements Iterator<TypeDefinition>, Iterable<TypeDefinition> {
		private final TypeDefinition typeDefinition;
		private final Iterator<TypeDescription.Generic> it;
		private TypeDefinition next;

		private SafeInterfaceIterator(TypeDefinition typeDefinition) {
			this.typeDefinition = typeDefinition;
			Iterator it = null;
			try {
				it = typeDefinition.getInterfaces().iterator();
			} catch (Throwable e) {
				SafeInterfaceIterator.logException(typeDefinition, e);
			}
			this.it = it;
		}

		public boolean hasNext() {
			if (null != this.it && this.it.hasNext()) {
				try {
					this.next = this.it.next();
					return true;
				} catch (Throwable e) {
					SafeInterfaceIterator.logException(this.typeDefinition, e);
					return false;
				}
			}
			return false;
		}

		public TypeDefinition next() {
			return this.next;
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}

		public Iterator<TypeDefinition> iterator() {
			return this;
		}

		private static void logException(TypeDefinition typeDefinition, Throwable e) {
			if (logger.isLoggable(Level.FINE)) {
				logger.log(Level.FINE, "{0} trying to get interfaces for target {1}: {2}",
						new Object[] { e.getClass().getSimpleName(),
								StringConstantsUtils.safeTypeDefinitionName(typeDefinition), e.getMessage() });
			}
		}
	}
}
