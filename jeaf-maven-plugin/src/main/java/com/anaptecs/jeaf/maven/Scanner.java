/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven;

import java.util.List;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

public class Scanner {
  public ScanResult scan( List<String> pClassPathEntries ) {
    ClassGraph lScanner = new ClassGraph();
    lScanner.enableAllInfo();
    lScanner.overrideClasspath(pClassPathEntries);
    lScanner.enableAnnotationInfo();
    lScanner.enableInterClassDependencies();

    // lScanner.enableClassInfo();
    // lScanner.enableRealtimeLogging();
    return lScanner.scan();
  }

}
