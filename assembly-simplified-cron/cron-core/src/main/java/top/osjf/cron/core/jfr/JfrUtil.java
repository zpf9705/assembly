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


package top.osjf.cron.core.jfr;

import top.osjf.cron.core.repository.CronTaskInfo;

/**
 * JFR utility class, used to wrap tasks and generate JFR events.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public abstract class JfrUtil {
    /**
     * Wraps cron task with JFR event collection.
     * <p>
     * Decorates the original runnable task, automatically generating JFR events during task execution.
     * Used to monitor execution duration and exceptions for troubleshooting and performance analysis.
     *
     * @param raw           original cron task business logic
     * @param cronTaskInfo  cron task metadata including task name, cron expression for JFR event
     * @return wrapped Runnable with JFR instrumentation
     */
    public static Runnable withJfr(Runnable raw, CronTaskInfo cronTaskInfo) {
        return new JfrAdaptationRunnable(raw, cronTaskInfo);
    }

    /**
     * Executes runnable task and automatically collects JFR event.
     * <p>
     * Wraps the raw task via {@link #withJfr(Runnable, CronTaskInfo)} and runs it synchronously.
     *
     * @param raw           the original task to execute
     * @param cronTaskInfo  the cron task metadata
     */
    public static void executeWithJfr(Runnable raw, CronTaskInfo cronTaskInfo)
    {
        withJfr(raw, cronTaskInfo).run();
    }
}
