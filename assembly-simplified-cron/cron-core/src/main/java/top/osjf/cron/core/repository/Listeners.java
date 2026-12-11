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

import java.lang.annotation.*;

/**
 * Annotation for the whitelist of scheduled task listeners.
 *
 * <p>Whitelist mode: Declares the set of listener names allowed for the current scheduled
 * task. When the framework loads the task, only listeners within this list will participate
 * in task listening. If used together with {@link ExcludeListeners}, filtering by whitelist
 * takes precedence, then listeners in the exclude list will be removed.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Listeners {
    /**
     * @return Array of listener names for the whitelist.
     */
    String[] value();
}
