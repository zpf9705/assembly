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
 * <p>Used to hold high-priority configurations when registering scheduled tasks.
 * Explicitly set properties in this class take precedence over the {@link Listeners}
 * and {@link ExcludeListeners} annotations. A non-{@code null} property value will be
 * used first; if {@code null}, the configuration declared on the annotation will be
 * used as fallback.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public abstract class PriorityRegistrar {

    @Nullable protected String[] listenerNames;

    @Nullable protected String[] excludeListenerNames;

    /**
     * Explicitly set the listener whitelist, which has higher priority than {@link Listeners}
     * during task registration.
     * @param listenerNames listener name array
     */
    public void setListenerNames(String[] listenerNames) {
        this.listenerNames = listenerNames;
    }

    /**
     * Explicitly set the listener blacklist, which has higher priority than {@link ExcludeListeners}
     * during task registration.
     * @param excludeListenerNames excluded listener name array
     */
    public void setExcludeListenerNames(String[] excludeListenerNames) {
        this.excludeListenerNames = excludeListenerNames;
    }
}
