/**
 * Copyright 2004 - 2021 anaptecs GmbH, Burgstr. 96, 72764 Reutlingen, Germany
 *
 * All rights reserved.
 */
package com.anaptecs.jeaf.maven.test.rest;

import javax.ws.rs.Path;

public class MethodWithRESTAnnotation {
  @Path("api/do")
  public String get( ) {
    return "Hello World!";
  }
}
