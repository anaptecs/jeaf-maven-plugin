/**
 * Copyright 2004 - 2020 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test.workload;

import com.anaptecs.jeaf.workload.annotations.ElasticWorkloadConfig;
import com.anaptecs.jeaf.workload.annotations.EndpointsGroup;
import com.anaptecs.jeaf.workload.annotations.HTTPMethod;
import com.anaptecs.jeaf.workload.annotations.Resource;
import com.anaptecs.jeaf.workload.annotations.WorkloadMapping;

@ElasticWorkloadConfig(
    workloadMapping = @WorkloadMapping(
        pipeline = ElasticPipeline.class,
        endpoints = @EndpointsGroup(
            resources = @Resource(path = "api/execute", httpMethods = { HTTPMethod.GET, HTTPMethod.POST }),
            endpointURLs = { "api/abc", "api/xyz" })))
public interface ElasticWorkloadConfiguration {

}
