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


package top.osjf.cron.spring.scheduler;

import org.springframework.scheduling.support.ScheduledMethodRunnable;
import top.osjf.commons.util.compat.ArrayUtils;
import top.osjf.cron.core.repository.AttributePriorityRegistrar;
import top.osjf.cron.spring.annotation.Cron;

/**
 * Wrapper for {@link ScheduledMethodRunnable} with attribute priority registrar.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public class AttributePriorityScheduledMethodRunnable extends ScheduledMethodRunnable {

    private final AttributePriorityRegistrar attributePriorityRegistrar = new AttributePriorityRegistrar() {};

    public AttributePriorityScheduledMethodRunnable(ScheduledMethodRunnable raw) {
        super(raw.getTarget(), raw.getMethod());
    }

    public AttributePriorityRegistrar getAttributePriorityRegistrar() {
        return attributePriorityRegistrar;
    }

    /**
     * Create wrapped runnable only when cron has listener settings
     * @param raw original runnable
     * @param cron cron config
     * @return wrapped runnable or raw
     */
    public static Runnable create(ScheduledMethodRunnable raw, Cron cron) {
        if (ArrayUtils.isEmpty(cron.listeners()) && ArrayUtils.isEmpty(cron.excludeListeners())) {
            return raw;
        }
        AttributePriorityScheduledMethodRunnable runnable
                = new AttributePriorityScheduledMethodRunnable(raw);
        runnable.getAttributePriorityRegistrar().setListenerNames(cron.listeners());
        runnable.getAttributePriorityRegistrar().setExcludeListenerNames(cron.excludeListeners());
        return runnable;
    }
}
