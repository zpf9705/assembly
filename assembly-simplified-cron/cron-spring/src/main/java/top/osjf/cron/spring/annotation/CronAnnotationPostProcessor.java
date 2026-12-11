/*
 * Copyright 2024-? the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.osjf.cron.spring.annotation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.AopInfrastructureBean;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.support.MergedBeanDefinitionPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.env.Environment;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import top.osjf.commons.util.compat.ArrayUtils;
import top.osjf.cron.core.lifecycle.Lifecycle;
import top.osjf.cron.core.listener.CronListener;
import top.osjf.cron.core.repository.AnnotationMethodRegistrar;
import top.osjf.cron.core.repository.CronMethodRunnable;
import top.osjf.cron.core.repository.CronTask;
import top.osjf.cron.core.repository.CronTaskRepository;
import top.osjf.cron.spring.CronTaskPropertyKey;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Bean post-processor that registers methods annotated with {@link Cron @Cron} to
 * be invoked by a {@link CronTaskRepository} according to the "cron" expression
 * provided via the annotation.
 *
 * <p>This post-processor is automatically registered in the configuration
 * {@link CronTaskConfiguration} according to any of the following:
 * <ul>
 * <li>{@code top.osjf.cron.spring.hutool.EnableHutoolCronTaskRegister}
 * <a href="https://central.sonatype.com/artifact/top.osjf.cron/cron-spring-hutool">here</a></li>
 * <li>{@code top.osjf.cron.spring.quartz.EnableQuartzCronTaskRegister}
 * <a href="https://central.sonatype.com/artifact/top.osjf.cron/cron-spring-quartz">here</a></li>
 * <li>{@code top.osjf.cron.spring.cron4j.EnableCron4jCronTaskRegister}
 * <a href="https://central.sonatype.com/artifact/top.osjf.cron/cron-spring-cron4j">here</a></li>
 * </ul>
 *
 * <p>Automatically detect instances of {@link CronTaskRepository CronTaskRepository},
 * {@link CronListener CronListener}, {@link Lifecycle Lifecycle} in the container,
 * and after collection is complete (copying the logic from
 * {@link CronAnnotationPostProcessor#postProcessAfterInitialization} during
 * the collection process), automatically register and start.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 1.0.0
 * @see Cron
 * @see Crones
 * @see CronTaskRepository
 * @see CronListener
 * @see top.osjf.cron.core.listener.ListenerContext
 * @see top.osjf.cron.core.lifecycle.Lifecycle
 */
public class CronAnnotationPostProcessor implements ApplicationContextAware,
        EnvironmentAware, ApplicationListener<ContextRefreshedEvent>, MergedBeanDefinitionPostProcessor {

    private static final Logger logger = LoggerFactory.getLogger(CronAnnotationPostProcessor.class);

    private ApplicationContext applicationContext;

    private Environment environment;

    private final Set<Class<?>> nonAnnotatedClasses = Collections.newSetFromMap(new ConcurrentHashMap<>(16));

    private final Set<AnnotationMethodRegistrar> cronTasks = Collections.newSetFromMap(new ConcurrentHashMap<>(16));

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void setEnvironment(@NonNull Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessMergedBeanDefinition(@NonNull RootBeanDefinition beanDefinition, @NonNull Class<?> beanType,
                                                @NonNull String beanName) {
    }

    @Nullable
    @Override
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {

        if (bean instanceof AopInfrastructureBean || bean instanceof TaskScheduler ||
                bean instanceof ScheduledExecutorService || bean instanceof CronTaskRepository) {
            // Ignore AOP infrastructure such as scoped proxies.
            return bean;
        }

        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(bean);
        if (!this.nonAnnotatedClasses.contains(targetClass) &&
                AnnotationUtils.isCandidateClass(targetClass, Arrays.asList(Cron.class, Crones.class))) {
            Map<Method, Set<Cron>> annotatedMethods = MethodIntrospector.selectMethods(targetClass,
                    (MethodIntrospector.MetadataLookup<Set<Cron>>) method -> {
                        Set<Cron> scheduledAnnotations = AnnotatedElementUtils.getMergedRepeatableAnnotations(
                                method, Cron.class, Crones.class);
                        return (!scheduledAnnotations.isEmpty() ? scheduledAnnotations : null);
                    });
            if (annotatedMethods.isEmpty()) {
                this.nonAnnotatedClasses.add(targetClass);
                if (logger.isTraceEnabled()) {
                    logger.trace("No @Cron annotations found on bean class: " + targetClass);
                }
            } else {
                // Non-empty set of methods
                annotatedMethods.forEach((method, cronAnnotations) ->
                        cronAnnotations.forEach(cron -> processCron(cron, method, bean)));
                if (logger.isTraceEnabled()) {
                    logger.trace(annotatedMethods.size() + " @Cron methods processed on bean '" + beanName +
                            "': " + annotatedMethods);
                }
            }
        }
        return bean;
    }

    @Override
    public void onApplicationEvent(@NonNull ContextRefreshedEvent event) {
        if (event.getApplicationContext() == this.applicationContext) {
            // Running in an ApplicationContext -> register tasks this late...
            // giving other ContextRefreshedEvent listeners a chance to perform
            // their work at the same time (e.g. Spring Batch's job registration).
            finishRegistration();
        }
    }

    /**
     * Process the given {@code @Cron} method declaration on the given bean.
     *
     * @param cron   the {@code @Cron} annotation
     * @param method the method that the annotation has been declared on
     * @param bean   the target bean instance
     * @see #createRunnable(Object, Method)
     * @since 1.0.3
     */
    protected void processCron(Cron cron, Method method, Object bean) {
        String[] profiles = cron.profiles();
        synchronized (this.cronTasks) {
            // No environment specified, or the specified profile matches the currently activated environment.
            boolean matchProfile = ArrayUtils.isEmpty(profiles)
                    || Arrays.stream(profiles)
                    .anyMatch(profileName -> ArrayUtils.contains(environment.getActiveProfiles(), profileName));
            if (matchProfile) {
                // Prioritize the expression configured in the @Cron annotation.
                // If blank, resolve the {@link Expression} annotation on the target method automatically.
                String expression = cron.expression();
                AnnotationMethodRegistrar cronTask;

                if (StringUtils.hasText(expression)) {
                    cronTask = new AnnotationMethodRegistrar(new CronTask(expression, createRunnable(bean, method)));
                } else {
                    cronTask = new AnnotationMethodRegistrar(bean, method);
                }

                // Set the listener display to prioritize whitelist settings
                String[] listeners = cron.listeners();
                if (ArrayUtils.isNotEmpty(listeners)) {
                    cronTask.setListenerNames(listeners);
                }
                // Set the listener display to prioritize blacklisting
                String[] excludeListeners = cron.excludeListeners();
                if (ArrayUtils.isNotEmpty(excludeListeners)) {
                    cronTask.setExcludeListenerNames(excludeListeners);
                }

                cronTasks.add(cronTask);
            }
        }
    }

    /**
     * Create a {@link Runnable} for the given bean instance,
     * calling the specified scheduled method.
     * <p>The default implementation creates a {@link CronMethodRunnable}.
     *
     * @param target the target bean instance
     * @param method the scheduled method to call
     * @since 1.0.3
     */
    private CronMethodRunnable createRunnable(Object target, Method method) {
        Assert.isTrue(method.getParameterCount() == 0,
                "Only no-arg methods may be annotated with @Cron");
        Method invocableMethod = AopUtils.selectInvocableMethod(method, target.getClass());
        return new CronMethodRunnable(target, invocableMethod);
    }

    /**
     * Perform registration work after collecting scheduled task information.
     */
    private void finishRegistration() {
        // Check the number of specific interface beans to determine their unique existence.
        checkRepositoryBeanNumber();
        CronTaskRepository cronTaskRepository = applicationContext.getBean(CronTaskRepository.class);

        // Register the scheduled task listener collection.
        Collection<CronListener> listeners = applicationContext.getBeansOfType(CronListener.class).values();
        for (CronListener listener : listeners) {
            cronTaskRepository.addListener(listener);
        }

        // Register the scheduled task collection.
        for (AnnotationMethodRegistrar cronTask : cronTasks) {
            cronTask.registerFor(cronTaskRepository);
        }

        // Print registration summary log
        logger.info("[CronAnnotationPostProcessor] Annotated cron tasks loaded successfully. " +
                        "Registered task count: {}, loaded listener count: {}", cronTasks.size(), listeners.size());

        // Auto start cron task repository if auto-startup switch is enabled and not running
        if (environment.getProperty(CronTaskPropertyKey.AUTO_STARTUP, boolean.class, true)
                && !cronTaskRepository.isStarted()) {
            cronTaskRepository.start();
        }

        // clare registered task instances.
        cronTasks.clear();
    }

    private void checkRepositoryBeanNumber() {
        Map<String, CronTaskRepository> beansOfType = applicationContext.getBeansOfType(CronTaskRepository.class);
        int size = beansOfType.size();
        Assert.state(size == 1,
                "expected single matching bean but found " + size + ": " +
                        StringUtils.collectionToCommaDelimitedString(beansOfType.keySet()));
    }
}
