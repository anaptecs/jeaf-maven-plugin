/**
 * Copyright 2004 - 2020 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test.workload;

import com.anaptecs.jeaf.workload.annotations.WorkloadManagementConfig;
import com.anaptecs.jeaf.workload.api.RequestType;
import com.anaptecs.jeaf.workload.api.WorkloadErrorHandler;
import com.anaptecs.jeaf.workload.api.WorkloadManager;

@WorkloadManagementConfig(workloadManagerImpl = TestWorkloadManagerImpl.class)
public class TestWorkloadManagerImpl implements WorkloadManager {

  @Override
  public void execute( RequestType pRequestType, WorkloadErrorHandler pErrorHandler, Runnable pRequest ) {
  }

  @Override
  public boolean isPipelineOverloaded( RequestType pRequestType ) {
    return false;
  }
}
