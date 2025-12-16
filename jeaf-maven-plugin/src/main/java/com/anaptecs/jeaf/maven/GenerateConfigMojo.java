/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.annotation.WebFilter;
import javax.servlet.annotation.WebServlet;
import javax.ws.rs.Path;
import javax.ws.rs.ext.Provider;

import org.apache.maven.artifact.DependencyResolutionRequiredException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.project.MavenProject;

import com.anaptecs.jeaf.core.annotations.ComponentFactory;
import com.anaptecs.jeaf.core.annotations.CoreConfig;
import com.anaptecs.jeaf.core.annotations.CoreFactory;
import com.anaptecs.jeaf.core.annotations.EJBClientServiceChannelConfig;
import com.anaptecs.jeaf.core.annotations.EJBContainerConfig;
import com.anaptecs.jeaf.core.annotations.JEAFActivityImpl;
import com.anaptecs.jeaf.core.annotations.LifecycleManagerFactory;
import com.anaptecs.jeaf.core.annotations.SchedulerCredentials;
import com.anaptecs.jeaf.core.annotations.SchedulingConfig;
import com.anaptecs.jeaf.core.annotations.SecurityConfig;
import com.anaptecs.jeaf.core.annotations.ServiceProviderFactory;
import com.anaptecs.jeaf.fastlane.annotations.FastLaneConfig;
import com.anaptecs.jeaf.fastlane.api.FastLane;
import com.anaptecs.jeaf.json.annotations.ModuleFactory;
import com.anaptecs.jeaf.json.annotations.ObjectMapperConfig;
import com.anaptecs.jeaf.spi.persistence.annotations.PersistenceConfig;
import com.anaptecs.jeaf.tools.annotations.EncodingToolsConfig;
import com.anaptecs.jeaf.tools.annotations.EncryptionToolsConfig;
import com.anaptecs.jeaf.tools.annotations.MonitoringToolsConfig;
import com.anaptecs.jeaf.tools.annotations.NetworkingToolsConfig;
import com.anaptecs.jeaf.tools.annotations.StreamToolsConfig;
import com.anaptecs.jeaf.tools.annotations.ToolsImplementation;
import com.anaptecs.jeaf.tools.annotations.XMLToolsConfig;
import com.anaptecs.jeaf.tools.api.Tools;
import com.anaptecs.jeaf.tools.api.performance.Stopwatch;
import com.anaptecs.jeaf.tools.api.performance.TimePrecision;
import com.anaptecs.jeaf.workload.annotations.ElasticWorkloadConfig;
import com.anaptecs.jeaf.workload.annotations.PipelineConfig;
import com.anaptecs.jeaf.workload.annotations.StaticWorkloadConfig;
import com.anaptecs.jeaf.workload.annotations.WorkloadManagementConfig;
import com.anaptecs.jeaf.workload.api.Workload;
import com.anaptecs.jeaf.xfun.annotations.AppInfo;
import com.anaptecs.jeaf.xfun.annotations.ConfigurationProviderConfig;
import com.anaptecs.jeaf.xfun.annotations.DatatypeConverterImpl;
import com.anaptecs.jeaf.xfun.annotations.MessageResource;
import com.anaptecs.jeaf.xfun.annotations.RuntimeInfo;
import com.anaptecs.jeaf.xfun.annotations.StartupInfoConfig;
import com.anaptecs.jeaf.xfun.annotations.StartupInfoWriterImpl;
import com.anaptecs.jeaf.xfun.annotations.TraceConfig;
import com.anaptecs.jeaf.xfun.annotations.TraceObjectFormatter;
import com.anaptecs.jeaf.xfun.annotations.XFunConfig;
import com.anaptecs.jeaf.xfun.impl.info.VersionInfoHelper;

import io.github.classgraph.ScanResult;

@Mojo(
    name = "GenerateJEAFConfig",
    defaultPhase = LifecyclePhase.PROCESS_TEST_CLASSES,
    threadSafe = true,
    requiresDependencyResolution = ResolutionScope.TEST)

public class GenerateConfigMojo extends AbstractMojo {
  /**
   * Name of the base package under which all X-Fun configuration files are located.
   */
  public static final String JEAF_META_INF_DIRECTORY = "META-INF/JEAF";

  /**
   * Reference to Maven project. Reference will be injected by Maven and can not be configured via POM.
   */
  @Parameter(defaultValue = "${project}", required = true, readonly = true)
  private MavenProject project;

  /**
   * Reference to Maven session. Reference will be injected by Maven and can not be configured via POM.
   */
  @Parameter(defaultValue = "${session}", required = true, readonly = true)
  private MavenSession session;

  /**
   * Configuration parameter defines the output directory to which the generated JEAF configuration files should be
   * written. The plugin will analyze therefore all dependencies that are not of scope "test".
   * 
   * At least one of "resourceGenDirectory" or "testResourceGenDirectory" has to be set.
   */
  @Parameter(name = "resourceGenDirectory", required = false)
  private String resourceGenDirectory;

  /**
   * Configuration parameter defines the output directory to which the generated JEAF configuration files for test scope
   * should be written. The plugin will analyze therefore all dependencies including also those of scope "test".
   * 
   * At least one of "resourceGenDirectory" or "testResourceGenDirectory" has to be set.
   */
  @Parameter(name = "testResourceGenDirectory", required = false)
  private String testResourceGenDirectory;

  /**
   * This mojo also supports writing files to target directory. There the target directory has to be passed through this
   * configuration parameter.
   */
  @Parameter(name = "targetDirectory", required = false)
  private String targetDirectory;

  /**
   * This mojo also supports writing files to target test directory. There the target directory has to be passed through
   * this configuration parameter.
   */
  @Parameter(name = "testTargetDirectory", required = false)
  private String testTargetDirectory;

  /**
   * Parameter can be used to include classes that match some specific pattern. The pattern matching mechanism is rather
   * simple. Thus only the following variants are supported:
   * <ul>
   * <li><code>com.anaptecs.jeaf.*</code> means that all classes whose name starts with "com.anaptecs.jeaf." will be
   * included</li>
   * <li><code>*.MessageConstant</code> means that all classes whose name ends with ".MessageConstant" will be
   * included</li>
   * <li><code>*.MessageConstant*</code> means that all classes whose name contains ".MessageConstant" will be
   * included</li>
   * <li><code>com.anaptecs.jeaf.components.MessageConstants</code> means that class with name
   * "com.anaptecs.jeaf.components.MessageConstants" will be included</li>
   * </ul>
   * 
   * Either configuration parameter "includes" or "excludes" can be used but not both.
   */
  @Parameter(name = "includes")
  private List<String> includes = new ArrayList<>(0);

  /**
   * Parameter can be used to exclude classes that match some specific pattern. The pattern matching mechanism is rather
   * simple. Thus only the following variants are supported:
   * <ul>
   * <li><code>com.anaptecs.jeaf.*</code> means that all classes whose name starts with "com.anaptecs.jeaf." will be
   * excluded</li>
   * <li><code>*.MessageConstant</code> means that all classes whose name ends with ".MessageConstant" will be
   * excluded</li>
   * <li><code>*.MessageConstant*</code> means that all classes whose name contains ".MessageConstant" will be
   * excluded</li>
   * <li><code>com.anaptecs.jeaf.components.MessageConstants</code> means that class with name
   * "com.anaptecs.jeaf.components.MessageConstants" will be excluded</li>
   * </ul>
   * 
   * Either configuration parameter "includes" or "excludes" can be used but not both.
   */
  @Parameter(name = "excludes")
  private List<String> excludes = new ArrayList<>();

  /**
   * In order to simplify configuration of JEAF Maven Plugin it defines as list of default exclusions that will be
   * applied in case that exclusions are possible. If you do not want the exclusions to be applied then you have to set
   * this parameter to false.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean enableDefaultExcludes;

  /**
   * If parameter is set to true then META-INF directory will be cleaned before new configuration files will be
   * generated.
   */
  @Parameter(defaultValue = "false", required = false)
  private boolean cleanMetaInfDirectory;

  /**
   * If parameter is set to true then plugin does not generate any configuration files but only runs cleanup.
   */
  @Parameter(defaultValue = "false", required = false)
  private boolean cleanOnly;

  /**
   * Plugin scans the class path for message resources (@MessageResource) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectMessageResources;

  /**
   * Plugin scans the class path for component factories (@ComponentFactory) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectComponentFactories;

  /**
   * Plugin scans the class path for service provider factories (@ServiceProviderFactory) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectServiceProviderFactories;

  /**
   * Plugin scans the class path for activity implementation (@JEAFActivityImpl) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectActivities;

  /**
   * Plugin scans the class path for application info (@AppInfo) and generates the corresponding JEAF configuration
   * file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectAppInfo;

  /**
   * Plugin scans the class path for information about the runtime environment (@RuntimeInfo) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectRuntimeInfo;

  /**
   * Plugin scans the class path for configuration provider config (@ConfigurationProviderConfig) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectConfigurationProviderConfig;

  /**
   * Plugin scans the class path for trace configuration (@TraceConfig) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectTraceConfig;

  /**
   * Plugin scans the class path for trace object formatters (@TraceObjectFormatter) and generates the corresponding
   * JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectTraceObjectFormatter;

  /**
   * Plugin scans the class path for JEAF X-Fun configuration (@XFunConfig) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectXFunConfig;

  /**
   * Plugin scans the class path for lifecycle manager factories (@LifecycleManagerFactory) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectLifecycleManagerFactory;

  /**
   * Plugin scans the class path for datatype converters (@DatatypeConverterImpl) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectDatatypeConverterImpls;

  /**
   * Plugin scans the class path for JEAF Tools configurations (@ToolsImplementation) and generates the corresponding
   * JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectToolsImplementation;

  /**
   * Plugin scans the class path for a startup info configuration (@StartupInfoConfig) and generates the corresponding
   * JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectStartupInfoConfig;

  /**
   * Plugin scans the class path for startup info writers (@StartupInfoWriterImpl) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectStartupInfoWriterImpl;

  /**
   * Plugin scans the class path for JEAF Core factories (@CoreFactory) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectCoreFactory;

  /**
   * Plugin scans the class path for JEAF Core configurations (@CoreConfig) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectCoreConfig;

  /**
   * Plugin scans the class path for JEAF JSON configurations (@ObjectMapperConfig) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectObjectMapperConfig;

  /**
   * Plugin scans the class path for JEAF ObjectMapperModuleFactories (@ObjectMapperModuleFactory) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectModuleFactories;

  /**
   * Plugin scans the class path for JEAF scheduling configuration (@SchedulingConfig) and generates the corresponding
   * JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectSchedulingConfig;

  /**
   * Plugin scans the class path for JEAF security configuration (@SecurityConfig) and generates the corresponding JEAF
   * configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectSecurityConfig;

  /**
   * Plugin scans the class path for JEAF scheduler credentials (@SchedulerCredentials) and generates the corresponding
   * JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectSchedulerCredentials;

  /**
   * Plugin scans the class path for JEAF workload manager configuration (@WorkloadManagementConfig) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectWorkloadManagerConfig;

  /**
   * Plugin scans the class path for JEAF workload mappings (@StaticWorkloadConfig and @ElasticWorkloadConfig) and
   * generates the corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectWorkloadMappings;

  /**
   * Plugin scans the class path for JEAF workload pipeline configurations (@PipelineConfig) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectPipelineConfig;

  /**
   * Plugin scans the class path for JEAF EJB Client Service Channel configuration (@EJBClientServiceChannelConfig) and
   * generates the corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectEJBClientServiceChannelConfig;

  /**
   * Plugin scans the class path for JEAF EJB Container configuration (@EJBContainerConfig) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectEJBContainerConfig;

  /**
   * Plugin scans the class path for JEAF Persistence configurations (@PersistenceConfig) and generates the
   * corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectPersistenceConfig;

  /**
   * Plugin scans the class path for JEAF FastLane web server configuration (@Path, @WebServlet and @WebFilter) and
   * generates the corresponding JEAF configuration file.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean detectFastLaneConfig;

  /**
   * If parameter is set to true then a resource file containing version information will be generated.
   */
  @Parameter(defaultValue = "true", required = false)
  private boolean createVersionInfo;

  /**
   * When using explicit configuration detection then you explicitly have to define which configurations should be
   * detected.
   */
  @Parameter
  private ExplicitConfig explicitConfigurationDetection;

  @Parameter(defaultValue = "${project.version}", required = true, readonly = true)
  private String version;

  @Parameter(defaultValue = AppInfo.VERSION_INFO_PATH, required = false)
  private String versionInfoPath;

  private NameFilter filter;

  /**
   * Method starts execution of this plugin.
   */
  @Override
  public void execute( ) throws MojoExecutionException, MojoFailureException {
    try {
      this.configurePlugin();

      // Prepare default exclusions
      List<String> lDefaultExcludes;
      if (enableDefaultExcludes == true) {
        lDefaultExcludes =
            Arrays.asList("org.glassfish.jersey.*", "com.anaptecs.jeaf.fastlane.impl.ManagementResource");
        this.getLog().info("Adding default excludes: " + lDefaultExcludes);
      }
      else {
        lDefaultExcludes = Collections.emptyList();
      }

      // Create new name filter
      filter = new NameFilter(includes, excludes, lDefaultExcludes);

      // Run clean up
      if (cleanMetaInfDirectory == true) {
        this.cleanMetaInfDirectories();
      }

      // Start generation of config files.
      if (cleanOnly == false) {
        if (resourceGenDirectory != null || testResourceGenDirectory != null) {
          // Scan classpath for standard resources (not test scope)
          if (resourceGenDirectory != null) {
            this.generateConfigs(false);
          }
          // Scan classpath for test scope.
          if (testResourceGenDirectory != null) {
            this.generateConfigs(true);
          }
        }
        // We need at least one output directory for the configuration files.
        else {
          throw new MojoFailureException(
              "'resourceGenDirectory' or 'testRessourceGenDirectory' or both must be configured. Please check plugins configuration.");
        }
      }
    }
    catch (IOException e) {
      throw new MojoFailureException(e.getMessage(), e);
    }
    catch (DependencyResolutionRequiredException e) {
      throw new MojoFailureException(e.getMessage(), e);
    }
    catch (RuntimeException | Error e) {
      this.getLog().error(e);
      throw new MojoFailureException(e.getMessage(), e);
    }
  }

  private void configurePlugin( ) {
    // Ensure that the right Log4J2 configuration file will be used.
    System.setProperty("log4j2.configurationFile", "jeaf-maven-plugin-log4j2.xml");

    // Configuration detection is configured to work in explicit mode.
    if (explicitConfigurationDetection != null) {
      this.disableAll();

      // X-Fun configuration should be detected.
      if (explicitConfigurationDetection.detectXFunConfigs == true) {
        // X-Fun configurations
        createVersionInfo = true;
        detectAppInfo = true;
        detectConfigurationProviderConfig = true;
        detectDatatypeConverterImpls = true;
        detectMessageResources = true;
        detectRuntimeInfo = true;
        detectStartupInfoConfig = true;
        detectStartupInfoWriterImpl = true;
        detectTraceConfig = true;
        detectTraceObjectFormatter = true;
        detectXFunConfig = true;
      }

      // Tools configuration should be detected.
      if (explicitConfigurationDetection.detectToolsConfigs == true) {
        // Tools configurations
        detectToolsImplementation = true;
      }

      // Core configurations should be detected.
      if (explicitConfigurationDetection.detectCoreConfigs == true) {
        // Core configurations
        detectActivities = true;
        detectComponentFactories = true;
        detectCoreConfig = true;
        detectCoreFactory = true;
        detectEJBClientServiceChannelConfig = true;
        detectEJBContainerConfig = true;
        detectLifecycleManagerFactory = true;
        detectSchedulerCredentials = true;
        detectSchedulingConfig = true;
        detectSecurityConfig = true;
        detectServiceProviderFactories = true;
      }

      // JEAF JSON configurations should be detected.
      if (explicitConfigurationDetection.detectJSONConfigs == true) {
        detectObjectMapperConfig = true;
        detectModuleFactories = true;
      }

      // Persistence configurations should be detected.
      if (explicitConfigurationDetection.detectPersistenceConfigs == true) {
        // Persistence configurations
        detectPersistenceConfig = true;
      }

      // Workload configurations should be detected.
      if (explicitConfigurationDetection.detectWorkloadConfigs == true) {
        // Workload configurations
        detectPipelineConfig = true;
        detectWorkloadManagerConfig = true;
        detectWorkloadMappings = true;
      }

      // Fast Lane configurations should be detected.
      if (explicitConfigurationDetection.detectFastLaneConfig == true) {
        detectFastLaneConfig = true;
      }
    }
    // By default everything should be detected.
    else {
      // That's our default, so nothing to do.
    }
  }

  private void disableAll( ) {
    // X-Fun configurations
    createVersionInfo = false;
    detectAppInfo = false;
    detectXFunConfig = false;
    detectConfigurationProviderConfig = false;
    detectDatatypeConverterImpls = false;
    detectMessageResources = false;
    detectRuntimeInfo = false;
    detectStartupInfoConfig = false;
    detectStartupInfoWriterImpl = false;
    detectTraceConfig = false;
    detectTraceObjectFormatter = false;

    // Tools configurations
    detectToolsImplementation = false;

    // Core configurations
    detectActivities = false;
    detectComponentFactories = false;
    detectCoreConfig = false;
    detectCoreFactory = false;
    detectObjectMapperConfig = false;
    detectModuleFactories = false;
    detectEJBClientServiceChannelConfig = false;
    detectEJBContainerConfig = false;
    detectLifecycleManagerFactory = false;
    detectSchedulerCredentials = false;
    detectSchedulingConfig = false;
    detectSecurityConfig = false;
    detectServiceProviderFactories = false;

    // Persistence configurations
    detectPersistenceConfig = false;

    // Workload configurations
    detectPipelineConfig = false;
    detectWorkloadManagerConfig = false;
    detectWorkloadMappings = false;

    // Fast Lane configurations
    detectFastLaneConfig = false;
  }

  private void cleanMetaInfDirectories( ) {
    // Delete standard resource gen directory with all its content.
    if (resourceGenDirectory != null) {
      String lMetaInfDirectory = resourceGenDirectory + File.separatorChar + JEAF_META_INF_DIRECTORY;
      File lDirectory = new File(lMetaInfDirectory);
      if (lDirectory.exists() == true) {
        this.getLog().info("Cleaning directory " + lMetaInfDirectory);
        Tools.getFileTools().deleteRecursive(lMetaInfDirectory);
      }
    }
    // Delete test resource gen directory with all its content.
    if (testResourceGenDirectory != null) {
      String lMetaInfDirectory = testResourceGenDirectory + File.separatorChar + JEAF_META_INF_DIRECTORY;
      File lDirectory = new File(lMetaInfDirectory);
      if (lDirectory.exists() == true) {
        this.getLog().info("Cleaning directory " + lMetaInfDirectory);
        Tools.getFileTools().deleteRecursive(lMetaInfDirectory);
      }
    }
  }

  public void generateConfigs( boolean pTestScope ) throws IOException, DependencyResolutionRequiredException {
    // Scan all dependencies
    ScanResult lScanResult = null;
    AnnotationBasedConfigGenerator lGenerator = null;
    try {
      // Scan classpath of project
      // As scanning of classpath may be rather time consuming the start a stop watch to measure it.
      Stopwatch lStopwatch = Tools.getPerformanceTools().createStopwatch("Classpath scan took: ", TimePrecision.MILLIS);
      lStopwatch.start();

      // Resolve path of all dependencies.
      List<String> lClasspathPaths = this.getDependencyPaths(pTestScope);

      // Scan class path
      Scanner lScanner = new Scanner();
      lScanResult = lScanner.scan(lClasspathPaths);

      // Map<ClassInfo, ClassInfoList> lDependencyMap = lScanResult.getClassDependencyMap();
      // for (ClassInfo lNextClass : lDependencyMap.keySet()) {
      // this.getLog().info(lNextClass.getName() + ":");
      // ClassInfoList lDependentClasses = lDependencyMap.get(lNextClass);
      // for (ClassInfo lNext : lDependentClasses) {
      // this.getLog().info(" " + lNext.getName() + " " + lNext.getClasspathElementFile());
      // }
      // }

      lGenerator = new AnnotationBasedConfigGenerator(resourceGenDirectory, testResourceGenDirectory, targetDirectory,
          testTargetDirectory, lScanResult, getLog(), lClasspathPaths);

      // Write some trace about duration of classpath scan.
      lStopwatch.stopAndTrace();

      // Build list with all annotations that are supported.
      List<AnnotationProcessingConfig> lSupportedAnnotations = new ArrayList<>();

      // Annotation @MessageResource
      lSupportedAnnotations.add(new AnnotationProcessingConfig(MessageResource.class,
          MessageResource.MESSAGE_RESOURCES_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectMessageResources));

      // Annotation @ComponentFactory
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ComponentFactory.class,
          ComponentFactory.COMPONENT_FACTORIES_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectComponentFactories));

      // Annotation @ServiceProviderFactory
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ServiceProviderFactory.class,
          ServiceProviderFactory.SERVICE_PROVIDER_FACTORIES_PATH, ClassOccurrencePolicy.ALL_CLASSES,
          detectServiceProviderFactories));

      // Annotation @JEAFActivityImpl
      lSupportedAnnotations.add(new AnnotationProcessingConfig(JEAFActivityImpl.class,
          JEAFActivityImpl.ACTIVITIY_IMPL_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectActivities));

      // Annotation @AppInfo
      lSupportedAnnotations.add(new AnnotationProcessingConfig(AppInfo.class, AppInfo.APP_INFO_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectAppInfo));

      // Annotation @RuntimeInfo
      lSupportedAnnotations.add(new AnnotationProcessingConfig(RuntimeInfo.class, RuntimeInfo.RUNTIME_INFO_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectRuntimeInfo));

      // Annotation @ConfigurationProviderConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ConfigurationProviderConfig.class,
          ConfigurationProviderConfig.CONFIGURATION_PROVIDER_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS,
          detectConfigurationProviderConfig));

      // Annotation @TraceConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(TraceConfig.class, TraceConfig.TRACE_CONFIG_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectTraceConfig));

      // Annotation @TraceObjectFormatter
      lSupportedAnnotations.add(
          new AnnotationProcessingConfig(TraceObjectFormatter.class, TraceObjectFormatter.TRACE_OBJECT_FORMATTER_PATH,
              ClassOccurrencePolicy.ALL_CLASSES, detectTraceObjectFormatter));

      // Annotation @XFunConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(XFunConfig.class, XFunConfig.XFUN_CONFIG_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectXFunConfig));

      // Annotation @LifecycleManagerFactory
      lSupportedAnnotations.add(new AnnotationProcessingConfig(LifecycleManagerFactory.class,
          LifecycleManagerFactory.LIFECYCLE_MANAGER_FACTORY_PATH, ClassOccurrencePolicy.FIRST_CLASS,
          detectLifecycleManagerFactory));

      // Annotation @DatatypeConverterImpl
      lSupportedAnnotations.add(
          new AnnotationProcessingConfig(DatatypeConverterImpl.class, DatatypeConverterImpl.DATATYPE_CONVERTERS_PATH,
              ClassOccurrencePolicy.ALL_CLASSES, detectDatatypeConverterImpls));

      // Annotation @ToolsImplementation
      boolean lSorted = false;
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ToolsImplementation.class,
          ToolsImplementation.TOOLS_IMPL_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectToolsImplementation, lSorted));

      // Annotation @EncodingToolsConfig
      lSupportedAnnotations
          .add(new AnnotationProcessingConfig(EncodingToolsConfig.class, EncodingToolsConfig.ENCODING_TOOLS_CONFIG_PATH,
              ClassOccurrencePolicy.FIRST_CLASS, detectToolsImplementation));

      // Annotation @EncryptionToolsConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(EncryptionToolsConfig.class,
          EncryptionToolsConfig.ENCRYPTION_TOOLS_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS,
          detectToolsImplementation));

      // Annotation @StreamToolsConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(StreamToolsConfig.class,
          StreamToolsConfig.STREAM_TOOLS_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectToolsImplementation));

      // Annotation @XMLToolsConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(XMLToolsConfig.class,
          XMLToolsConfig.XML_TOOLS_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectToolsImplementation));

      // Annotation @NetworkingToolsConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(NetworkingToolsConfig.class,
          NetworkingToolsConfig.NETWORKING_TOOLS_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS,
          detectToolsImplementation));

      // Annotation @MonitoringToolsConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(MonitoringToolsConfig.class,
          MonitoringToolsConfig.MONITORING_TOOLS_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS,
          detectToolsImplementation));

      // Annotation @StartupInfoConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(StartupInfoConfig.class,
          StartupInfoConfig.STARTUP_INFO_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectStartupInfoConfig));

      // Annotation @StartupInfoWriterImpl
      lSupportedAnnotations.add(
          new AnnotationProcessingConfig(StartupInfoWriterImpl.class, StartupInfoWriterImpl.STARTUP_INFO_WRITERS_PATH,
              ClassOccurrencePolicy.ALL_CLASSES, detectStartupInfoWriterImpl));

      // Annotation @CoreFactory
      lSupportedAnnotations.add(new AnnotationProcessingConfig(CoreFactory.class, CoreFactory.JEAF_CORE_FACTORY_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectCoreFactory));

      // Annotation @CoreConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(CoreConfig.class, CoreConfig.JEAF_CORE_CONFIG_PATH,
          ClassOccurrencePolicy.FIRST_CLASS, detectCoreConfig));

      // Annotation @SchedulingConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(SchedulingConfig.class,
          SchedulingConfig.SCHEDULING_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectSchedulingConfig));

      // Annotation @SecurityConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(SecurityConfig.class,
          SecurityConfig.SECURITY_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectSecurityConfig));

      // Annotation @SchedulerCredentials
      lSupportedAnnotations.add(new AnnotationProcessingConfig(SchedulerCredentials.class,
          SchedulerCredentials.SCHEDULER_CREDENTIALS_CONFIG_PATH, ClassOccurrencePolicy.ONE_CLASS_ONLY,
          detectSchedulerCredentials));

      // Annotation @WorkloadManagementConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(WorkloadManagementConfig.class,
          Workload.WORKLOAD_MANAGER_RESOURCE_PATH, ClassOccurrencePolicy.ONE_CLASS_ONLY, detectWorkloadManagerConfig));

      // Annotation @PipelineConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(PipelineConfig.class, Workload.PIPELINES_RESOURCE_PATH,
          ClassOccurrencePolicy.ALL_CLASSES, detectPipelineConfig));

      // Annotation @StaticWorkloadConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(StaticWorkloadConfig.class,
          Workload.STATIC_WORKLOADS_RESOURCE_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectWorkloadMappings));

      // Annotation @ElasticWorkloadConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ElasticWorkloadConfig.class,
          Workload.ELASTIC_WORKLOADS_RESOURCE_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectWorkloadMappings));

      // Annotation @EJBClientServiceChannelConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(EJBClientServiceChannelConfig.class,
          EJBClientServiceChannelConfig.EJB_CLIENT_SERVICE_CHANNEL_CONFIG_RESOURCE_PATH,
          ClassOccurrencePolicy.ONE_CLASS_ONLY, detectEJBClientServiceChannelConfig));

      // Annotation @EJBContainerConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(EJBContainerConfig.class,
          EJBContainerConfig.EJB_CONTAINER_CONFIG_RESOURCE_PATH, ClassOccurrencePolicy.ONE_CLASS_ONLY,
          detectEJBContainerConfig));

      // Annotation @ObjectMapperConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ObjectMapperConfig.class,
          ObjectMapperConfig.OBJECT_MAPPER_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectObjectMapperConfig));

      // Annotation @ModuleFactory
      lSupportedAnnotations.add(new AnnotationProcessingConfig(ModuleFactory.class,
          ModuleFactory.MODULE_FACTORY_CONFIG_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectModuleFactories));

      // Annotation @PersistenceConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(PersistenceConfig.class,
          PersistenceConfig.PERSISTENCE_CONFIG_PATH, ClassOccurrencePolicy.ALL_CLASSES, detectPersistenceConfig));

      // Annotation @Path
      lSupportedAnnotations.add(new AnnotationProcessingConfig(Path.class, FastLane.REST_RESOURCE_CONFIG_PATH,
          ClassOccurrencePolicy.ALL_CLASSES, detectFastLaneConfig));

      // Annotation @WebServlet
      lSupportedAnnotations.add(new AnnotationProcessingConfig(WebServlet.class, FastLane.SERVLET_CONFIG_PATH,
          ClassOccurrencePolicy.ALL_CLASSES, detectFastLaneConfig));

      // Annotation @WebFilter
      lSupportedAnnotations.add(new AnnotationProcessingConfig(WebFilter.class, FastLane.FILTER_CONFIG_PATH,
          ClassOccurrencePolicy.ALL_CLASSES, detectFastLaneConfig));

      // Annotation @Provider
      lSupportedAnnotations.add(new AnnotationProcessingConfig(Provider.class, FastLane.PROVIDER_CONFIG_PATH,
          ClassOccurrencePolicy.ALL_CLASSES, detectFastLaneConfig));

      // Annotation @FastLaneConfig
      lSupportedAnnotations.add(new AnnotationProcessingConfig(FastLaneConfig.class,
          FastLaneConfig.FAST_LANE_CONFIG_PATH, ClassOccurrencePolicy.FIRST_CLASS, detectFastLaneConfig));

      // Generate config files for all annotations
      for (AnnotationProcessingConfig lAnnotationProcessingConfig : lSupportedAnnotations) {
        // If annotation detection is enabled then we run the generator.
        if (lAnnotationProcessingConfig.isEnabled() == true) {
          lGenerator.generate(lAnnotationProcessingConfig, filter, pTestScope);
        }
      }

      // Create version info file
      if (createVersionInfo == true) {
        Log lLog = this.getLog();
        lLog.info(" ");
        lLog.info("Version-Info:");

        Date lBuildStartTime = session.getStartTime();
        String lCreationDate = Tools.getDateTools().toTimestampString(lBuildStartTime);
        List<String> lProperties = new ArrayList<>();
        lProperties.add(VersionInfoHelper.VERSION + "=" + version);
        lProperties.add(VersionInfoHelper.CREATION_DATE + "=" + lCreationDate);

        for (String lValue : lProperties) {
          lLog.info("    " + lValue);
        }
        lLog.info(" ");

        // Write config file
        lGenerator.writeConfigFile(lProperties, versionInfoPath, pTestScope);
      }
    }
    finally {
      if (lScanResult != null) {
        lScanResult.close();
      }
    }
  }

  /**
   * Method resolves all dependencies of the project under which the mojo is executed.
   * 
   * @param pTestScope Parameter defines if all compile and runtime dependencies should be resolved only or also test
   * dependencies in addition.
   * @return {@link List} List with paths of all dependencies. These paths represent the classpath entries. The method
   * never returns null.
   * @throws IOException
   * @throws DependencyResolutionRequiredException
   */
  private List<String> getDependencyPaths( boolean pTestScope )
    throws IOException, DependencyResolutionRequiredException {
    // Resolve all dependencies for current project. Therefore we have to distinguish between test and normal scope.
    List<String> lDependencyPaths;

    // We are in test scope. In this case we have to use the test class path.
    if (pTestScope == true) {
      lDependencyPaths = project.getTestClasspathElements();
    }
    // In standard scope we can resolve our classpath through the artifacts.
    else {
      lDependencyPaths = project.getRuntimeClasspathElements();
    }

    // Before we return the result we have to filter out all *.ear and *.war archives.
    lDependencyPaths = lDependencyPaths.stream().filter(s -> s.endsWith(".ear") == false && s.endsWith(".war") == false)
        .collect(Collectors.toList());

    // Write log about resolved dependencies
    this.getLog().info("Detected the following Maven dependencies:");
    for (String lNextclasspathEntry : lDependencyPaths) {
      this.getLog().info("    " + lNextclasspathEntry);
    }

    // Return path of all classpath entries.
    return lDependencyPaths;
  }
}
