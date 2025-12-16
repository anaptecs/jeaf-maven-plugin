/**
 * Copyright 2004 - 2019 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.anaptecs.jeaf.maven.NameFilter;

import junit.framework.TestCase;

public class NameFilterTest extends TestCase {
  @Test
  public void testNameFilterCreations( ) {
    List<String> lIncludes = new ArrayList<>();
    lIncludes.add("com.anaptecs.*");

    new NameFilter(lIncludes, null, Collections.emptyList());
    new NameFilter(null, lIncludes, Collections.emptyList());
    new NameFilter(null, null, Collections.emptyList());
    new NameFilter(lIncludes, new ArrayList<>(), Collections.emptyList());
    new NameFilter(new ArrayList<>(), lIncludes, Collections.emptyList());
    new NameFilter(new ArrayList<>(), null, Collections.emptyList());

    try {
      new NameFilter(lIncludes, lIncludes, Collections.emptyList());
      fail("Exception expected.");
    }
    catch (RuntimeException e) {
      // Nothing to do. Exception is expected.
    }

    try {
      new NameFilter(lIncludes, new ArrayList<>(), null);
      fail("Exception expected.");
    }
    catch (IllegalArgumentException e) {
      // Nothing to do. Exception is expected.
    }
  }

  @Test
  public void testNameFilterIncludes( ) {
    List<String> lIncludes = new ArrayList<>();
    lIncludes.add("com.anaptecs.*");

    NameFilter lFilter = new NameFilter(lIncludes, null, Collections.emptyList());

    // Check include filter
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.bnaptecs.A"));

    lIncludes.add("ch.anaptecs.jeaf.*");
    lFilter = new NameFilter(lIncludes, null, Collections.emptyList());

    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));

    lIncludes.add("*MessageConstants");
    lFilter = new NameFilter(lIncludes, null, Collections.emptyList());
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));

    lIncludes.add("*bnaptecs*");
    lFilter = new NameFilter(lIncludes, null, Collections.emptyList());
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));

    lIncludes.add("java.util.List");
    lFilter = new NameFilter(lIncludes, null, Collections.emptyList());
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));
  }

  @Test
  public void testNameFilterExcludes( ) {
    List<String> lExcludes = new ArrayList<>();
    lExcludes.add("com.anaptecs.*");

    NameFilter lFilter = new NameFilter(null, lExcludes, Collections.emptyList());

    // Check include filter
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));

    lExcludes.add("ch.anaptecs.jeaf.*");
    lFilter = new NameFilter(null, lExcludes, Collections.emptyList());

    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lExcludes.add("*MessageConstants");
    lFilter = new NameFilter(null, lExcludes, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lExcludes.add("*bnaptecs*");
    lFilter = new NameFilter(null, lExcludes, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lExcludes.add("java.util.List");
    lFilter = new NameFilter(null, lExcludes, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));
  }

  @Test
  public void testNameFilterNoFiltering( ) {
    NameFilter lFilter = new NameFilter(null, null, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lFilter = new NameFilter(new ArrayList<>(), null, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lFilter = new NameFilter(new ArrayList<>(), new ArrayList<>(), Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    lFilter = new NameFilter(null, new ArrayList<>(), Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));
  }

  @Test
  public void testNameFilterWithDefaults( ) {
    NameFilter lFilter = new NameFilter(null, null, Collections.emptyList());
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("java.util.List"));

    List<String> lDefaultExcludes = new ArrayList<>();
    lDefaultExcludes.add("java.util.*");
    lFilter = new NameFilter(new ArrayList<>(), null, lDefaultExcludes);
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));

    lFilter = new NameFilter(new ArrayList<>(), Arrays.asList("ch.anaptecs.jeaf.A"), lDefaultExcludes);
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));

    lFilter = new NameFilter(null, new ArrayList<>(), lDefaultExcludes);
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("ch.anaptecs.jeaf.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("com.bnaptecs.A"));
    TestCase.assertEquals("", false, lFilter.isFilteredOut("de.weeasy.api.MyMessageConstants"));
    TestCase.assertEquals("", true, lFilter.isFilteredOut("java.util.List"));
  }
}
