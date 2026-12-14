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


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.osjf.commons.util.Assert;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * <p>Per-task listener binding: holds the whitelist and blacklist of listener
 * names for a single scheduled task.
 *
 * <p>An empty whitelist means no restriction (all listeners); an empty blacklist
 * means exclude nothing. Names are those returned by
 * {@link top.osjf.cron.core.listener.CronListener#getName()}, matched exactly
 * (case-sensitive).
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
public final class ListenerBinding {

    private final Logger logger = LoggerFactory.getLogger(ListenerBinding.class);

    private final CronListenerRepository listenerRepository;

    /** Whitelist: empty means no restriction, i.e. all listeners. */
    private final Set<String> listeners = new LinkedHashSet<>();

    /** Blacklist: empty means exclude nothing. */
    private final Set<String> excludeListeners = new LinkedHashSet<>();

    public ListenerBinding(CronListenerRepository listenerRepository) {
        Assert.notNull(listenerRepository, "listenerRepository must not be null");
        this.listenerRepository = listenerRepository;
    }

    /**
     * Add a listener name to the whitelist.
     *
     * @param listenerName listener name, as returned by
     *                     {@link top.osjf.cron.core.listener.CronListener#getName()}
     */
    public void addListener(String listenerName) {
        Assert.hasText(listenerName, "listenerName must not be null");
        checkListenerExists(listenerName);
        listeners.add(listenerName);
    }

    /**
     * Add multiple listener names to the whitelist.
     *
     * @param listenerNames set of listener names
     */
    public void addListeners(Set<String> listenerNames) {
        Assert.notEmpty(listenerNames, "listenerNames must not be empty");
        for (String listenerName : listenerNames)
            checkListenerExists(listenerName);
        listeners.addAll(listenerNames);
    }

    /**
     * Add multiple listener names to the whitelist.
     *
     * @param listenerNames array of listener names
     */
    public void addListeners(String... listenerNames) {
        Assert.notEmpty(listenerNames, "listenerNames must not be empty");
        for (String listenerName : listenerNames)
            checkListenerExists(listenerName);
        Collections.addAll(this.listeners, listenerNames);
    }

    /**
     * Add a listener name to the blacklist.
     *
     * @param excludeListener listener name, as returned by
     *                     {@link top.osjf.cron.core.listener.CronListener#getName()}
     */
    public void addExcludeListener(String excludeListener) {
        Assert.hasText(excludeListener, "excludeListener must not be null");
        checkListenerExists(excludeListener);
        excludeListeners.add(excludeListener);
    }

    /**
     * Add multiple listener names to the blacklist.
     *
     * @param excludeListenerNames set of listener names
     */
    public void addExcludeListeners(Set<String> excludeListenerNames) {
        Assert.notEmpty(excludeListenerNames, "excludeListenerNames must not be empty");
        for (String listenerName : excludeListenerNames)
            checkListenerExists(listenerName);
        excludeListeners.addAll(excludeListenerNames);
    }

    /**
     * Add multiple listener names to the blacklist.
     *
     * @param excludeListenerNames array of listener names
     */
    public void addExcludeListeners(String... excludeListenerNames) {
        Assert.notEmpty(excludeListenerNames, "excludeListenerNames must not be empty");
        for (String listenerName : excludeListenerNames)
            checkListenerExists(listenerName);
        Collections.addAll(this.excludeListeners, excludeListenerNames);
    }

    /**
     * Check whether the listener corresponding to the name exists in the repository.
     * <p>
     * If it does not exist, only a warning log will be printed, and the binding record will still be
     * retained. After the listener with the same name is registered subsequently, the binding rule will
     * take effect automatically.
     *
     * @param listenerName the name of the listener to verify
     */
    private void checkListenerExists(String listenerName) {
        if (listenerRepository.getListener(listenerName) == null) {
            if (logger.isWarnEnabled()) {
                logger.warn("Cron listener named [{}] not found at binding time, the binding record has been saved. " +
                        "It will take effect automatically after the listener is registered later.", listenerName);
            }
        }
    }

    /**
     * Remove a listener name from the whitelist.
     *
     * @param listenerName listener name
     */
    public void removeListener(String listenerName) {
        listeners.remove(listenerName);
    }

    /**
     * Remove a listener name from the blacklist.
     *
     * @param excludeListenerName listener name
     */
    public void removeExcludeListener(String excludeListenerName) {
        excludeListeners.remove(excludeListenerName);
    }

    /**
     * Whether the name is present in the whitelist.
     *
     * @param listenerName listener name
     * @return {@code true} if present in the whitelist, otherwise {@code false}
     */
    public boolean containsListener(String listenerName) {
        return listeners.contains(listenerName);
    }

    /**
     * Whether the name is present in the blacklist.
     *
     * @param excludeListenerName listener name
     * @return {@code true} if present in the blacklist, otherwise {@code false}
     */
    public boolean containsExcludeListener(String excludeListenerName) {
        return excludeListeners.contains(excludeListenerName);
    }

    /**
     * Whether the whitelist is empty (empty = no restriction).
     *
     * @return {@code true} if the whitelist is empty
     */
    public boolean isListenersEmpty() {
        return listeners.isEmpty();
    }

    /**
     * Whether the blacklist is empty (empty = exclude nothing).
     *
     * @return {@code true} if the blacklist is empty
     */
    public boolean isExcludeListenersEmpty() {
        return excludeListeners.isEmpty();
    }

    /**
     * Read-only view of the whitelist, intended for iteration in the execution
     * phase; do not modify through it. Note: this is a read-only view, not a
     * snapshot — it still reflects concurrent modifications of the underlying
     * set, so callers must synchronize themselves if concurrent writes may occur
     * during iteration.
     *
     * @return read-only view of the whitelist
     */
    public Set<String> listenersView() {
        return Collections.unmodifiableSet(listeners);
    }

    /**
     * Read-only view of the blacklist, intended for iteration in the execution
     * phase; do not modify through it. Note: this is a read-only view, not a
     * snapshot — it still reflects concurrent modifications of the underlying
     * set, so callers must synchronize themselves if concurrent writes may occur
     * during iteration.
     *
     * @return read-only view of the blacklist
     */
    public Set<String> excludeListenersView() {
        return Collections.unmodifiableSet(excludeListeners);
    }
}
