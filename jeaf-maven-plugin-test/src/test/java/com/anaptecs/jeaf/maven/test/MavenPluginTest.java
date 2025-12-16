/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.Date;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import com.anaptecs.jeaf.core.api.JEAF;
import com.anaptecs.jeaf.core.api.MessageConstants;
import com.anaptecs.jeaf.maven.test.activities.ErstelleStreckenActivityImpl;
import com.anaptecs.jeaf.maven.test.messages.Message1;
import com.anaptecs.jeaf.maven.test.messages.Message2;
import com.anaptecs.jeaf.tools.api.Tools;
import com.anaptecs.jeaf.workload.api.Workload;
import com.anaptecs.jeaf.xfun.annotations.AppInfo;
import com.anaptecs.jeaf.xfun.api.XFun;
import com.anaptecs.jeaf.xfun.api.XFunMessages;
import com.anaptecs.jeaf.xfun.api.info.VersionInfo;
import com.anaptecs.jeaf.xfun.impl.info.VersionInfoHelper;

import junit.framework.TestCase;

public class MavenPluginTest extends TestCase {
  private static final String TEST_RESOURCE_PATH = "./src/test/resources-gen/";

  private static final String RESOURCE_PATH = "./src/main/resources-gen/";

  public static final String ACTIVITIES_PATH = JEAF.CORE_BASE_PATH + '/' + "Activities";

  public static final String MESSAGE_RESOURCES_PATH = XFun.X_FUN_BASE_PATH + '/' + "MessageResources";

  public void testGeneratedConfig( ) throws Exception {
    // Test generation of message resources config file.
    Set<String> lMessageResources = this.readConfigFile(RESOURCE_PATH + MESSAGE_RESOURCES_PATH);

    String lClassName = XFunMessages.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = MessageConstants.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.tools.api.ToolsMessages";
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.api.xfun.WorkloadMessages";
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = Message1.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = Message2.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    TestCase.assertEquals("Wrong amount of message resources", 6, lMessageResources.size());

    // Test generation of activities config file.
    Set<String> lActivities = this.readConfigFile(RESOURCE_PATH + ACTIVITIES_PATH);
    TestCase.assertEquals("Wrong amount of activities", 0, lActivities.size());
  }

  public void testGeneratedTestConfig( ) throws Exception {
    // Test generation of message resources config file.
    Set<String> lMessageResources = this.readConfigFile(TEST_RESOURCE_PATH + MESSAGE_RESOURCES_PATH);
    TestCase.assertEquals("Wrong amount of message resources", 3, lMessageResources.size());

    String lClassName = Message1.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = Message2.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.maven.test.YetAnotherMessageResource";
    TestCase.assertTrue("Message resource " + lClassName, lMessageResources.contains(lClassName));

    // Test generation of activities config file.
    Set<String> lActivities = this.readConfigFile(TEST_RESOURCE_PATH + ACTIVITIES_PATH);
    TestCase.assertEquals("Wrong amount of activities", 1, lActivities.size());
    lClassName = ErstelleStreckenActivityImpl.class.getName();
    TestCase.assertTrue("Message resource " + lClassName, lActivities.contains(lClassName));
  }

  public void testGeneratedVersionInfo( ) throws IOException {
    Properties lProperties = new Properties();
    lProperties.load(new FileInputStream(TEST_RESOURCE_PATH + AppInfo.VERSION_INFO_PATH));

    // Check time difference between creation date and now.
    String lCreationDateString = lProperties.getProperty(VersionInfoHelper.CREATION_DATE);
    String lVersionString = lProperties.getProperty(VersionInfoHelper.VERSION);
    Date lCreationDate = Tools.getDateTools().toDate(lCreationDateString);
    VersionInfo lVersionInfo = new VersionInfo(lVersionString, lCreationDate);

    int lTimeDifferenceInMinutes = Tools.getDateTools().calculateTimeDifferenceInMinutes(lCreationDate);
    TestCase.assertTrue("Time difference must not be larger than 20 minutes", 20 > lTimeDifferenceInMinutes);

    TestCase.assertFalse("Real version info expected. Found UNKNOWN_VERSION.",
        VersionInfo.UNKNOWN_VERSION.equals(lVersionInfo));
  }

  public void testWorkloadConfigFileGeneration( ) throws IOException {
    // Check WorkloadManager config file
    Set<String> lConfig = this.readConfigFile(TEST_RESOURCE_PATH + Workload.WORKLOAD_MANAGER_RESOURCE_PATH);
    TestCase.assertEquals("Wrong amount of classes", 1, lConfig.size());
    String lClassName = "com.anaptecs.jeaf.maven.test.workload.TestWorkloadManagerImpl";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));

    // Check pipelines config file
    lConfig = this.readConfigFile(TEST_RESOURCE_PATH + Workload.PIPELINES_RESOURCE_PATH);
    TestCase.assertEquals("Wrong amount of classes", 4, lConfig.size());

    lClassName = "com.anaptecs.jeaf.maven.test.workload.DefaultPipeline";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.maven.test.workload.ElasticPipeline";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.maven.test.workload.MinimalPipeline";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.maven.test.workload.StaticPipeline";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));

    // Check static workloads config file
    lConfig = this.readConfigFile(TEST_RESOURCE_PATH + Workload.STATIC_WORKLOADS_RESOURCE_PATH);
    TestCase.assertEquals("Wrong amount of classes", 2, lConfig.size());

    lClassName = "com.anaptecs.jeaf.maven.test.workload.MinimalStaticWorkloadConfiguration";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));
    lClassName = "com.anaptecs.jeaf.maven.test.workload.StaticWorkloadConfiguration";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));

    // Check elastic workloads config file
    lConfig = this.readConfigFile(TEST_RESOURCE_PATH + Workload.ELASTIC_WORKLOADS_RESOURCE_PATH);
    TestCase.assertEquals("Wrong amount of classes", 1, lConfig.size());

    lClassName = "com.anaptecs.jeaf.maven.test.workload.ElasticWorkloadConfiguration";
    TestCase.assertTrue("Message resource " + lClassName, lConfig.contains(lClassName));
  }

  private Set<String> readConfigFile( String pPath ) throws IOException {
    BufferedReader lReader = null;
    try {
      lReader = new BufferedReader(new FileReader(pPath));
      return lReader.lines().collect(Collectors.toSet());
    }
    finally {
      if (lReader != null) {
        lReader.close();
      }
    }
  }
}
