/*
 * Copyright 2026-? the original author or authors.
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


package top.osjf.cron.core.repository;

import top.osjf.commons.lang.Nullable;

/**
 * Priority registrar for task registration.
 *
 * <p>Used to hold high-priority configurations during scheduled task registration.
 * Properties explicitly set via the setter methods in this class take precedence over
 * their corresponding task annotations. A non-{@code null} property value will be used
 * first; if {@code null}, the configuration declared on the corresponding annotation
 * will be used as fallback.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public abstract class AttributePriorityRegistrar {

    @Nullable protected String name;

    @Nullable protected String description;

    @Nullable protected Boolean disallowConcurrentExecution;

    @Nullable protected Integer runTimes;

    @Nullable protected RunningTimeout runningTimeout;

    @Nullable protected String[] listenerNames;

    @Nullable protected String[] excludeListenerNames;

    /**
     * Explicitly set the task name, which has higher priority than {@link Name}
     * during task registration.
     * @param name the task name
     */
    public void setName(@Nullable String name) {
        this.name = name;
    }

    /**
     * Explicitly set the task description, which has higher priority than {@link Description}
     * during task registration.
     * @param description the task description
     */
    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    /**
     * Explicitly set whether the task disallows concurrent execution,
     * which has higher priority than {@link DisallowConcurrentExecution} during task registration.
     * @param disallowConcurrentExecution whether concurrent execution is prohibited
     */
    public void setDisallowConcurrentExecution(@Nullable Boolean disallowConcurrentExecution) {
        this.disallowConcurrentExecution = disallowConcurrentExecution;
    }

    /**
     * Explicitly set the maximum execution count of the task,
     * which has higher priority than {@link RunTimes} during task registration.
     * @param runTimes maximum execution count
     */
    public void setRunTimes(@Nullable Integer runTimes) {
        this.runTimes = runTimes;
    }

    /**
     * Explicitly set the running timeout configuration for the task,
     * which has higher priority than {@link RunTimeout} during task registration.
     * @param runningTimeout running timeout configuration
     */
    public void setRunningTimeout(@Nullable RunningTimeout runningTimeout) {
        this.runningTimeout = runningTimeout;
    }

    /**
     * Explicitly set the listener whitelist, which has higher priority than {@link Listeners}
     * during task registration.
     * @param listenerNames listener name array
     */
    public void setListenerNames(@Nullable String[] listenerNames) {
        this.listenerNames = listenerNames;
    }

    /**
     * Explicitly set the listener blacklist, which has higher priority than {@link ExcludeListeners}
     * during task registration.
     * @param excludeListenerNames excluded listener name array
     */
    public void setExcludeListenerNames(@Nullable String[] excludeListenerNames) {
        this.excludeListenerNames = excludeListenerNames;
    }
}
