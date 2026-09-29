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

import jdk.jfr.*;
import top.osjf.cron.core.repository.CronTaskInfo;

/**
 /**
 * JFR event for cron task single execution record.
 * <p>
 * This event is used in cron scheduling framework to capture task runtime information,
 * which helps performance troubleshooting and anomaly analysis.
 *
 * @author <a href="mailto:929160069@qq.com">zhangpengfei</a>
 * @since 3.0.2
 */
@Name("top.osjf.cron.core.jfr.TaskExecutionEvent")
@Label("Cron scheduled task execution event")
@Category({"Cron Framework", "Job Execution Events"})
@Description("Record the single execution information of cron scheduled tasks for performance diagnosis")
@StackTrace(false)
class TaskExecutionEvent extends Event {

    @Label("Execution ID")
    @Description("Unique ID for executing this task.")
    public String executionId;

    @Label("Task Name")
    public String taskName;

    @Label("Task Description")
    public String taskDescription;

    @Label("Cron Expression")
    public String cronExpression;

    @Label("Successful")
    @Description("True represents successful execution; False represents execution failure")
    public boolean success;

    @Label("Exception Message")
    public String exceptionMessage;

    @Label("Thread Name")
    @Description("Name of the thread executing this task")
    public String threadName;

    public TaskExecutionEvent(CronTaskInfo taskInfo) {
        executionId = taskInfo.getId();
        taskName = taskInfo.getName();
        taskDescription = taskInfo.getDescription();
        cronExpression = taskInfo.getExpression();
    }
}
