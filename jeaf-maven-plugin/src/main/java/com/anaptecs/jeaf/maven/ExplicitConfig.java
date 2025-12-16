/**
 * Copyright 2004 - 2020 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven;

import org.apache.maven.plugins.annotations.Parameter;

public class ExplicitConfig {
  /**
   * If set to true then configuration for JEAF X-Fun will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectXFunConfigs;

  /**
   * If set to true then configuration for JEAF Tools will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectToolsConfigs;

  /**
   * If set to true then configuration for JEAF Core will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectCoreConfigs;

  /**
   * If set to true then configuration for JEAF JSON will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectJSONConfigs;

  /**
   * If set to true then configuration for JEAF Persistence will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectPersistenceConfigs;

  /**
   * If set to true then configuration for JEAF Workload Management will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectWorkloadConfigs;

  /**
   * If set to true then configuration for JEAF Fast Lane will be generated.
   */
  @Parameter(defaultValue = "false", required = false)
  boolean detectFastLaneConfig;
}
