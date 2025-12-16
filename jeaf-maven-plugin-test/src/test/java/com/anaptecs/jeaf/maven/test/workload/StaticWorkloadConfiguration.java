/**
 * Copyright 2004 - 2020 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test.workload;

import com.anaptecs.jeaf.workload.annotations.EndpointsGroup;
import com.anaptecs.jeaf.workload.annotations.RequestPriority;
import com.anaptecs.jeaf.workload.annotations.StaticWorkloadConfig;
import com.anaptecs.jeaf.workload.annotations.WorkloadMapping;

@StaticWorkloadConfig(
    // Define parameters for static workload management
    maxExecutionTime = 100,
    maxLatency = 20,
    maxLatencyPercent = 33,

    // Define which pipeline that should be used for the following endpoints.
    workloadMapping = @WorkloadMapping(
        pipeline = StaticPipeline.class,
        endpoints = @EndpointsGroup(endpointURLs = "api/static"),
        requestPriority = RequestPriority.LOW))
public interface StaticWorkloadConfiguration {

}
