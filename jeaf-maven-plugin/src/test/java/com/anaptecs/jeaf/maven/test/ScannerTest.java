/**
 * Copyright 2004 - 2021 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.List;

import javax.ws.rs.Path;

import org.junit.jupiter.api.Test;

import com.anaptecs.jeaf.core.annotations.JEAFService;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;

public class ScannerTest {
  @Test
  public void testRESTAnnotationDetection( ) {
    ClassGraph lScanner = new ClassGraph();
    lScanner.enableAllInfo();
    lScanner.enableAnnotationInfo();
    lScanner.enableInterClassDependencies();

    lScanner.enableClassInfo();
    // lScanner.enableRealtimeLogging();
    ScanResult lResult = lScanner.scan();

    this.findClasses(lResult, Path.class.getName());
    this.findClasses(lResult, JEAFService.class.getName());
  }

  private void findClasses( ScanResult lResult, String lName ) {
    Target lAnnotation = Path.class.getAnnotation(Target.class);
    List<ElementType> lElementTypes = Arrays.asList(lAnnotation.value());
    if (lElementTypes.contains(ElementType.TYPE)) {
      ClassInfoList lClasses = lResult.getClassesWithAnnotation(lName);
      System.out.println("Class level annotation: " + lClasses);
    }
    if (lElementTypes.contains(ElementType.METHOD)) {
      ClassInfoList lClasses = lResult.getClassesWithMethodAnnotation(lName);
      System.out.println("Method level annotation: " + lClasses);
    }
  }
}
