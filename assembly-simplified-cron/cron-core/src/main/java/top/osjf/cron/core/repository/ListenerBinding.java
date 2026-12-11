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

    /** Whitelist: empty means no restriction, i.e. all listeners. */
    private final Set<String> listeners = new LinkedHashSet<>();

    /** Blacklist: empty means exclude nothing. */
    private final Set<String> excludeListeners = new LinkedHashSet<>();

    /**
     * Add a listener name to the whitelist.
     *
     * @param listenerName listener name, as returned by
     *                     {@link top.osjf.cron.core.listener.CronListener#getName()}
     */
    public void addListener(String listenerName) {
        listeners.add(listenerName);
    }

    /**
     * Add multiple listener names to the whitelist.
     *
     * @param listenerNames set of listener names
     */
    public void addListeners(Set<String> listenerNames) {
        listeners.addAll(listenerNames);
    }

    /**
     * Add multiple listener names to the whitelist.
     *
     * @param listenerNames array of listener names
     */
    public void addListeners(String... listenerNames) {
        Collections.addAll(this.listeners, listenerNames);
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
     * Add a listener name to the blacklist.
     *
     * @param listenerName listener name, as returned by
     *                     {@link top.osjf.cron.core.listener.CronListener#getName()}
     */
    public void addExcludeListener(String listenerName) {
        excludeListeners.add(listenerName);
    }

    /**
     * Add multiple listener names to the blacklist.
     *
     * @param listenerNames set of listener names
     */
    public void addExcludeListeners(Set<String> listenerNames) {
        excludeListeners.addAll(listenerNames);
    }

    /**
     * Add multiple listener names to the blacklist.
     *
     * @param excludeListenerNames array of listener names
     */
    public void addExcludeListeners(String... excludeListenerNames) {
        Collections.addAll(this.excludeListeners, excludeListenerNames);
    }

    /**
     * Remove a listener name from the blacklist.
     *
     * @param listenerName listener name
     */
    public void removeExcludeListener(String listenerName) {
        excludeListeners.remove(listenerName);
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
     * @param listenerName listener name
     * @return {@code true} if present in the blacklist, otherwise {@code false}
     */
    public boolean containsExcludeListener(String listenerName) {
        return excludeListeners.contains(listenerName);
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
