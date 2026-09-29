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

import top.osjf.commons.util.Assert;
import top.osjf.cron.core.repository.CronTaskInfo;

/**
 * JFR adaptation runnable wrapper for cron task.
 *
 * <p>Wraps original cron task logic, automatically create and record JFR
 * execution event during task running.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public class JfrAdaptationRunnable implements Runnable {

    private final Runnable raw;

    private final CronTaskInfo taskInfo;

    public JfrAdaptationRunnable(Runnable raw, CronTaskInfo taskInfo) {
        Assert.notNull(raw, "Raw Runnable must not be null");
        Assert.notNull(taskInfo, "Cron Task Info must not be null");
        this.raw = raw;
        this.taskInfo = taskInfo;
    }

    @Override
    public void run() {
        TaskExecutionEvent event = new TaskExecutionEvent(taskInfo);
        event.threadName = Thread.currentThread().getName();

        event.begin();
        try {
            raw.run();
            event.success = true;
        }
        catch (Throwable ex) {
            event.success = false;
            event.exceptionMessage
                    = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getName();
            throw ex;
        }
        finally {
            event.commit();
        }
    }
}
