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
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.core.type.MethodMetadata;
import top.osjf.commons.lang.NotNull;
import top.osjf.cron.core.jmx.JMXMetricsCronTaskRepository;
import top.osjf.cron.core.repository.CronTaskRepository;
import top.osjf.cron.spring.annotation.CronRepositoryBean;

/**
 * Bean post‑processor for auto‑wrapping {@link CronTaskRepository} with JMX metrics capability.
 * <p>
 * Automatically wrap the {@link CronTaskRepository} implementation class to enhance JMX metric monitoring
 * capabilities.
 * <ol>
 * <li>Detect Bean instances of type {@link CronTaskRepository} in the container that have not been packaged
 * by JMX;
 * </li>
 * <li>Prioritize determining whether the {@code @Bean} factory method of the Bean marks the custom annotation
 * {@link CronRepositoryBean}, Directly return the native {@link JMXMetricsCronTaskRepository} when tagging;
 * </li>
 * When unmarked, return the Spring adaptation wrapper class {@link SpringAdapterJMXMetricsCronTaskRepository},
 * Bridge the Spring lifecycle interface {@link org.springframework.beans.factory.InitializingBean}
 * {@link org.springframework.beans.factory.DisposableBean}, complete JMX MBean registration and destruction.
 * </li>
 * </ol>
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
class CronJmxMetricsBeanPostProcessor implements BeanPostProcessor, BeanDefinitionRegistryPostProcessor {

    private BeanDefinitionRegistry registry;

    @Override
    public Object postProcessBeforeInitialization(@NotNull Object bean, @NotNull String beanName) throws BeansException {
        if (bean instanceof CronTaskRepository && !(bean instanceof JMXMetricsCronTaskRepository)) {

            BeanDefinition beanDefinition = registry.getBeanDefinition(beanName);

            CronTaskRepository delegate = (CronTaskRepository) bean;
            if (beanDefinition instanceof AnnotatedBeanDefinition) {
                MethodMetadata factoryMethodMetadata
                        = ((AnnotatedBeanDefinition) beanDefinition).getFactoryMethodMetadata();
                if (factoryMethodMetadata != null && factoryMethodMetadata
                        .isAnnotated(CronRepositoryBean.class.getCanonicalName())) {
                    return new JMXMetricsCronTaskRepository(delegate);
                }
            }
            return new SpringAdapterJMXMetricsCronTaskRepository(delegate);
        }
        return bean;
    }

    @Override
    public void postProcessBeanDefinitionRegistry(@NotNull BeanDefinitionRegistry registry) throws BeansException {
        this.registry = registry;
    }

    @Override
    public void postProcessBeanFactory(@NotNull ConfigurableListableBeanFactory beanFactory) throws BeansException {
    }

    private static class SpringAdapterJMXMetricsCronTaskRepository
            extends JMXMetricsCronTaskRepository
            implements InitializingBean, DisposableBean {

        public SpringAdapterJMXMetricsCronTaskRepository(CronTaskRepository delegate) {
            super(delegate);
        }

        @Override
        public void afterPropertiesSet() throws Exception {
            initialize();
        }

        @Override
        public void destroy() {
            stop();
        }
    }
}
