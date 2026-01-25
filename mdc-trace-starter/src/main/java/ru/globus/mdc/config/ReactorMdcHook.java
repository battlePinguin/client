package ru.globus.mdc.config;

import org.slf4j.MDC;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import reactor.core.CoreSubscriber;
import reactor.core.publisher.Hooks;
import reactor.core.publisher.Operators;
import reactor.util.context.Context;
import ru.globus.mdc.properties.MdcTraceProperties;

import java.util.Map;

public class ReactorMdcHook implements InitializingBean, DisposableBean {

    private static final String HOOK_KEY = "mdcTraceContext";

    private final String mdcKey;

    public ReactorMdcHook(MdcTraceProperties properties) {
        this.mdcKey = properties.getMdcKey();
    }

    @Override
    public void afterPropertiesSet() {
        Hooks.onEachOperator(HOOK_KEY, Operators.lift((scannable, subscriber) -> new MdcContextLifter<>(subscriber, mdcKey)));
    }

    @Override
    public void destroy() {
        Hooks.resetOnEachOperator(HOOK_KEY);
    }

    private static final class MdcContextLifter<T> implements CoreSubscriber<T> {

        private final CoreSubscriber<? super T> actual;
        private final String mdcKey;
        private final String mdcValue;

        private MdcContextLifter(CoreSubscriber<? super T> actual, String mdcKey) {
            this.actual = actual;
            this.mdcKey = mdcKey;
            this.mdcValue = MDC.get(mdcKey);
        }

        @Override
        public void onSubscribe(org.reactivestreams.Subscription s) {
            actual.onSubscribe(s);
        }

        @Override
        public void onNext(T t) {
            withMdc(() -> actual.onNext(t));
        }

        @Override
        public void onError(Throwable t) {
            withMdc(() -> actual.onError(t));
        }

        @Override
        public void onComplete() {
            withMdc(actual::onComplete);
        }

        @Override
        public Context currentContext() {
            if (mdcValue == null || actual.currentContext().hasKey(mdcKey)) {
                return actual.currentContext();
            }
            return actual.currentContext().put(mdcKey, mdcValue);
        }

        private void withMdc(Runnable runnable) {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            String contextValue = currentContext().getOrDefault(mdcKey, null);
            if (contextValue != null) {
                MDC.put(mdcKey, contextValue);
            } else {
                MDC.remove(mdcKey);
            }
            try {
                runnable.run();
            } finally {
                if (previous == null) {
                    MDC.clear();
                } else {
                    MDC.setContextMap(previous);
                }
            }
        }
    }
}
