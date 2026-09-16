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


package top.osjf.spring.autoconfigure.cron;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import top.osjf.commons.lang.NotNull;
import top.osjf.cron.core.jmx.JMXMetricsCronTaskRepository;
import top.osjf.cron.core.repository.CronTaskRepository;

/**
 * Bean post‑processor for auto‑wrapping {@link CronTaskRepository} with JMX metrics capability.
 *
 * <p>Works at {@link #postProcessBeforeInitialization} phase: the target bean has been instantiated
 * and property‑injected, but its initialization callback has not yet been executed.
 * This avoids duplicate initialization of the raw delegate repository.
 *
 * <p>Wrapping condition:
 * <ul>
 * <li>Bean instance is {@link CronTaskRepository};</li>
 * <li>Not already a JMX‑metrics wrapped instance {@link JMXMetricsCronTaskRepository}, prevent repeated wrapping;
 * </li>
 * <li>No Micrometer {@code MeterRegistry} present in application environment.</li>
 * </ul>
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
class CronJmxMetricsBeanPostProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(@NotNull Object bean, @NotNull String beanName) throws BeansException {
        if (bean instanceof CronTaskRepository && !(bean instanceof JMXMetricsCronTaskRepository)) {
            return new JMXMetricsCronTaskRepository((CronTaskRepository) bean);
        }
        return bean;
    }
}
