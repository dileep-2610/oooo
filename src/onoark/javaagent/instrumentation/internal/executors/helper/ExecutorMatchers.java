package onoark.javaagent.instrumentation.internal.executors.helper;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.logging.Level;
import java.util.logging.Logger;

import onoark.javaagent.instrumentation.internal.executors.helper.ExecutorMatchers;
import onoark.javaagent.tooling.instrumentation.AgentElementMatchers;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;

public final class ExecutorMatchers {
	private static final Logger logger = Logger.getLogger(ExecutorMatchers.class.getName());
	private static final Set<String> INSTRUMENTED_EXECUTOR_NAMES;
	private static final List<String> INSTRUMENTED_EXECUTOR_PREFIXES;

	public static ElementMatcher.Junction<TypeDescription> executorNameMatcher() {
		return new ElementMatcher.Junction.AbstractBase<TypeDescription>() {

			@Override
			public boolean matches(TypeDescription target) {
				boolean allowed = INSTRUMENTED_EXECUTOR_NAMES.contains(target.getName());
				if (!allowed) {
					for (String name : INSTRUMENTED_EXECUTOR_PREFIXES) {
						if (!target.getName().startsWith(name))
							continue;
						allowed = true;
						break;
					}
				}
				if (logger.isLoggable(Level.FINE) && !allowed && ExecutorMatchers.isExecutor().matches(target)) {
					logger.log(Level.FINE, "Skipping executor instrumentation for {0}", target.getName());
				}
				return allowed;
			}
		};
	}

	public static ElementMatcher<TypeDescription> isExecutor() {
		return AgentElementMatchers.implementsInterface(ElementMatchers.named(Executor.class.getName()));
	}

	static ElementMatcher<TypeDescription> isThreadPoolExecutor() {
		return AgentElementMatchers.extendsClass(ElementMatchers.named(ThreadPoolExecutor.class.getName()));
	}

	private ExecutorMatchers() {
	}

	static {
		HashSet<String> combined = new HashSet<String>(Arrays.asList("akka.actor.ActorSystemImpl$$anon$1",
				"akka.dispatch.BalancingDispatcher", "akka.dispatch.Dispatcher",
				"akka.dispatch.Dispatcher$LazyExecutorServiceDelegate",
				"akka.dispatch.ExecutionContexts$sameThreadExecutionContext$", "akka.dispatch.forkjoin.ForkJoinPool",
				"akka.dispatch.ForkJoinExecutorConfigurator$AkkaForkJoinPool", "akka.dispatch.MessageDispatcher",
				"akka.dispatch.PinnedDispatcher",
				"hypertest.com.google.common.util.concurrent.AbstractListeningExecutorService",
				"hypertest.com.google.common.util.concurrent.MoreExecutors$ListeningDecorator",
				"hypertest.com.google.common.util.concurrent.MoreExecutors$ScheduledListeningDecorator",
				"io.netty.channel.epoll.EpollEventLoop", "io.netty.channel.epoll.EpollEventLoopGroup",
				"io.netty.channel.MultithreadEventLoopGroup", "io.netty.channel.nio.NioEventLoop",
				"io.netty.channel.nio.NioEventLoopGroup", "io.netty.channel.SingleThreadEventLoop",
				"io.netty.util.concurrent.AbstractEventExecutor", "io.netty.util.concurrent.AbstractEventExecutorGroup",
				"io.netty.util.concurrent.AbstractScheduledEventExecutor",
				"io.netty.util.concurrent.DefaultEventExecutor", "io.netty.util.concurrent.DefaultEventExecutorGroup",
				"io.netty.util.concurrent.GlobalEventExecutor",
				"io.netty.util.concurrent.MultithreadEventExecutorGroup",
				"io.netty.util.concurrent.SingleThreadEventExecutor", "java.util.concurrent.AbstractExecutorService",
				"java.util.concurrent.CompletableFuture$ThreadPerTaskExecutor",
				"java.util.concurrent.Executors$DelegatedExecutorService",
				"java.util.concurrent.Executors$FinalizableDelegatedExecutorService",
				"java.util.concurrent.ForkJoinPool", "java.util.concurrent.ScheduledThreadPoolExecutor",
				"java.util.concurrent.ThreadPoolExecutor", "java.util.concurrent.ThreadPerTaskExecutor",
				"org.apache.tomcat.util.threads.ThreadPoolExecutor", "org.eclipse.jetty.util.thread.QueuedThreadPool",
				"org.eclipse.jetty.util.thread.ReservedThreadExecutor",
				"org.glassfish.grizzly.threadpool.GrizzlyExecutorService", "org.jboss.threads.EnhancedQueueExecutor",
				"org.apache.pekko.dispatch.BalancingDispatcher", "org.apache.pekko.dispatch.Dispatcher",
				"org.apache.pekko.dispatch.Dispatcher$LazyExecutorServiceDelegate",
				"org.apache.pekko.dispatch.ExecutionContexts$sameThreadExecutionContext$",
				"org.apache.pekko.dispatch.ForkJoinExecutorConfigurator$PekkoForkJoinPool",
				"org.apache.pekko.dispatch.MessageDispatcher", "org.apache.pekko.dispatch.PinnedDispatcher",
				"play.api.libs.streams.Execution$trampoline$",
				"play.shaded.ahc.io.netty.util.concurrent.ThreadPerTaskExecutor",
				"scala.concurrent.forkjoin.ForkJoinPool", "scala.concurrent.Future$InternalCallbackExecutor$",
				"scala.concurrent.impl.ExecutionContextImpl"));
		INSTRUMENTED_EXECUTOR_NAMES = Collections.unmodifiableSet(combined);
		INSTRUMENTED_EXECUTOR_PREFIXES = Collections.singletonList("slick.util.AsyncExecutor$");
	}
}
