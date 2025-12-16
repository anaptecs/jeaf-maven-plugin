/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven;

import com.anaptecs.jeaf.xfun.annotations.AppInfo;
import com.anaptecs.jeaf.xfun.annotations.StartupInfoConfig;
import com.anaptecs.jeaf.xfun.annotations.TraceConfig;
import com.anaptecs.jeaf.xfun.annotations.XFunConfig;

@AppInfo(applicationID = "com.anaptecs.jeaf.maven.JEAFMavenPlugin", applicationName = "JEAF Maven Plugin")
@StartupInfoConfig(traceStartupInfo = false)
@TraceConfig(defaultLoggerName = "JEAF_MAVEN_PLUGIN", traceMessageFormat = "", exposeLoggersViaJMX = false)
@XFunConfig
public interface PluginConfiguration {
}
