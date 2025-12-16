/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test;

import com.anaptecs.jeaf.xfun.annotations.AppInfo;
import com.anaptecs.jeaf.xfun.annotations.RuntimeInfo;
import com.anaptecs.jeaf.xfun.api.info.RuntimeEnvironment;

@AppInfo(applicationID = "com.anaptecs.jeaf.maven.test.TestApp", applicationName = "Maven Plugin Test App")

@RuntimeInfo(runtimeEnvironment = RuntimeEnvironment.JSE)
public interface TestConfiguration {
  public static final String CLASS = TestConfiguration.class.getName();

}
