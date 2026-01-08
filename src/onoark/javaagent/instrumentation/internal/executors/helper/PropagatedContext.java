package onoark.javaagent.instrumentation.internal.executors.helper;

import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.opentelemetry.context.Context;
import onoark.javaagent.instrumentation.internal.executors.helper.PropagatedContext;

public final class PropagatedContext {
	private static final Logger logger = Logger.getLogger(PropagatedContext.class.getName());
	private static final AtomicReferenceFieldUpdater<PropagatedContext, Context> contextUpdater = AtomicReferenceFieldUpdater
			.newUpdater(PropagatedContext.class, Context.class, "context");
	private volatile Context context;

	void setContext(Context context) {
		Context currentPropagatedContext;
		boolean result = contextUpdater.compareAndSet(this, null, context);
		if (!result && (currentPropagatedContext = contextUpdater.get(this)) != context
				&& logger.isLoggable(Level.FINE)) {
			logger.log(Level.FINE,
					"Failed to propagate context because previous propagated context is already set; new: {0}, old: {1}",
					new Object[] { context, currentPropagatedContext });
		}
	}

	void clear() {
		contextUpdater.set(this, null);
	}

	Context getAndClear() {
		return contextUpdater.getAndSet(this, null);
	}

	public Context get() {
		return contextUpdater.get(this);
	}
}