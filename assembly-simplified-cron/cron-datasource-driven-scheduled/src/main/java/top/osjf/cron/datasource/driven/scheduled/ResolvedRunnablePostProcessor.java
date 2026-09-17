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


package top.osjf.cron.datasource.driven.scheduled;

import top.osjf.commons.lang.Nullable;

/**
 * Post‑processor for scheduler‑resolved task {@link Runnable} instance.
 *
 * <p>This is a framework SPI extension interface. It is triggered after the scheduler resolves target
 * task bean and target execution method, and before building the actual scheduled job.
 *
 * <p>Main capabilities for implementors:
 * <ul>
 *     <li>Wrap the original {@link Runnable} to add cross‑cut logic: monitoring, tracing, log, context
 *     transmission, exception interception</li>
 *     <li>Enhance execution behavior of the task</li>
 *     <li>Completely replace the original task {@link Runnable} with custom implementation</li>
 * </ul>
 *
 * <p>Multiple registered post‑processors work in <b>chained invocation</b>:
 * The return value of the former post‑processor is passed as {@code resolvedRunnable} input argument to
 * the next post‑processor.The final returned {@code Runnable} of the last processor will be submitted to
 * scheduler for scheduling execution.
 *
 * <p><b>Important constraints:</b>
 * <ol>
 *     <li>Do NOT modify internal state / properties of incoming {@link TaskElement} in post‑processing
 *     logic. Any property modification here will bypass the framework's task‑change notification mechanism
 *     and cause inconsistency between in‑memory model and persistent storage.</li>
 *     <li>Do NOT return {@code null}. If no enhancement is required, return the original {@code resolvedRunnable}
 *      directly.</li>
 *     <li>Implementor should not perform heavy blocking / time‑consuming operations within this post‑process method,
 *         this method runs in the scheduler task‑resolving phase and may block task registration.</li>
 *     <li>Any runtime exception thrown from this method will interrupt the registration of current task.
 *     </li>
 * </ol>
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public interface ResolvedRunnablePostProcessor {

    /**
     * Post‑process the resolved task {@link Runnable} instance.
     * @param resolvedRunnable the original task runnable resolved by scheduler.
     * @param taskElement task configuration metadata element, carries full definition information of current task.
     * @return final {@link Runnable} instance for scheduler execution. May return {@code null}: if returns
     * {@code null}, framework will fall back to use the original {@code resolvedRunnable} and no subsequent
     * ResolvedRunnablePostProcessors will be invoked. If you do not need any enhancement, you can explicitly
     * return the original {@code resolvedRunnable} directly.
     */
    @Nullable Runnable postProcessResolvedRunnable(Runnable resolvedRunnable, TaskElement taskElement);
}
