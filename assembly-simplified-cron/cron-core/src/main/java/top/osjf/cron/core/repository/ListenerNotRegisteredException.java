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

import top.osjf.cron.core.exception.CronFrameworkException;

/**
 * Thrown when a listener name is referenced but no listener is registered
 * under that name.
 *
 * <p>Typically raised during startup validation, after all listeners have been
 * registered. Callers can inspect {@link #getListenerName()} to find out which
 * name was missing.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public class ListenerNotRegisteredException extends CronFrameworkException {

    private static final long serialVersionUID = 4355271630517071447L;

    private final String listenerName;

    public ListenerNotRegisteredException(String listenerName) {
        super("Listener not registered: " + listenerName);
        this.listenerName = listenerName;
    }

    /**
     * Returns the listener name that was not registered.
     * @return the missing listener name
     */
    public String getListenerName() { return listenerName; }
}
