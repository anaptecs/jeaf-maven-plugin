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
    name = "ElasticPipeline",
    description = "High Throughput elastic pipeline",
    coreThreads = 1,
    maxThreads = 20,
    threadPriority = 10,
    maxQueueDepth = 20,
    queueType = QueueType.PRIORIZED,
    maxLatency = 200,
    timeUnit = TimeUnit.MILLISECONDS)

public interface ElasticPipeline {
}
