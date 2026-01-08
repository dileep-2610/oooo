package onoark.javaagent.bootstrap;

import net.bytebuddy.description.annotation.AnnotationDescription;
import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.description.method.ParameterDescription;
import net.bytebuddy.implementation.Implementation;
import net.bytebuddy.implementation.bind.MethodDelegationBinder;
import net.bytebuddy.implementation.bind.annotation.TargetMethodAnnotationDrivenBinder;
import net.bytebuddy.implementation.bytecode.assign.Assigner;
import net.bytebuddy.implementation.bytecode.constant.TextConstant;
import onoark.javaagent.bootstarp.annotation.InterceptorClassName;

public class InterceptorClassNameBinder
		implements TargetMethodAnnotationDrivenBinder.ParameterBinder<InterceptorClassName> {
	private final String interceptorClassName;

	public InterceptorClassNameBinder(String interceptorClassName) {
		this.interceptorClassName = interceptorClassName;
	}

	@Override
	public Class<InterceptorClassName> getHandledType() {
		return InterceptorClassName.class;
	}

	@Override
	public MethodDelegationBinder.ParameterBinding<?> bind(
			AnnotationDescription.Loadable<InterceptorClassName> annotation, MethodDescription methodDescription,
			ParameterDescription parameterDescription, Implementation.Target target, Assigner assigner,
			Assigner.Typing typing) {
		TextConstant stackManipulation = new TextConstant(this.interceptorClassName);
		if (!stackManipulation.isValid()) {
			return MethodDelegationBinder.ParameterBinding.Illegal.INSTANCE;
		}
		return new MethodDelegationBinder.ParameterBinding.Anonymous(stackManipulation);
	}
}