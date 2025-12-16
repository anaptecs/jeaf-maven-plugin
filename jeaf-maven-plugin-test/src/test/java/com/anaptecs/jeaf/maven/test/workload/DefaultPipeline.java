/**
 * Copyright 2004 - 2020 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test.workload;

import java.util.concurrent.TimeUnit;

import com.anaptecs.jeaf.workload.annotations.PipelineConfig;
import com.anaptecs.jeaf.workload.annotations.QueueType;

@PipelineConfig(
    name = "DefaultPipeline",
    description = "Default pipeline for all kinds of request that do not have a special pipeline configured",
    coreThreads = 1,
    maxThreads = 2,
    threadPriority = 5,
    maxQueueDepth = 50,
    queueType = QueueType.PRIORIZED,
    maxLatency = 200,
    timeUnit = TimeUnit.MILLISECONDS,
    defaultPipeline = true)

public interface DefaultPipeline {
}
