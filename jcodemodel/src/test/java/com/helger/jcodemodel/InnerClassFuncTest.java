/*
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS HEADER.
 *
 * Copyright (c) 1997-2010 Oracle and/or its affiliates. All rights reserved.
 * Portions Copyright 2013-2026 Philip Helger + contributors
 *
 * The contents of this file are subject to the terms of either the GNU
 * General Public License Version 2 only ("GPL") or the Common Development
 * and Distribution License("CDDL") (collectively, the "License").  You
 * may not use this file except in compliance with the License.  You can
 * obtain a copy of the License at
 * https://glassfish.dev.java.net/public/CDDL+GPL_1_1.html
 * or packager/legal/LICENSE.txt.  See the License for the specific
 * language governing permissions and limitations under the License.
 *
 * When distributing the software, include this License Header Notice in each
 * file and include the License file at packager/legal/LICENSE.txt.
 *
 * GPL Classpath Exception:
 * Oracle designates this particular file as subject to the "Classpath"
 * exception as provided by Oracle in the GPL Version 2 section of the License
 * file that accompanied this code.
 *
 * Modifications:
 * If applicable, add the following below the License Header, with the fields
 * enclosed by brackets [] replaced by your own identifying information:
 * "Portions Copyright [year] [name of copyright owner]"
 *
 * Contributor(s):
 * If you wish your version of this file to be governed by only the CDDL or
 * only the GPL Version 2, indicate your decision by adding "[Contributor]
 * elects to include this software in this distribution under the [CDDL or GPL
 * Version 2] license."  If you don't indicate a single choice of license, a
 * recipient has the option to distribute your version of this file under
 * either the CDDL, the GPL Version 2 or to extend the choice of license to
 * its licensees as provided above.  However, if you add GPL Version 2 code
 * and therefore, elected the GPL Version 2 license, then the option applies
 * only if the new code is made subject to such option by the copyright
 * holder.
 */
package com.helger.jcodemodel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.util.CodeModelTestsHelper;

public final class InnerClassFuncTest
{
  @Test
  public void innerClassesAreImported () throws Exception
  {
    final JCodeModel cm = JCodeModel.createUnified ();
    final JDefinedClass aClass = cm._class ("org.test.DaTestClass");
    final JDefinedClass daInner1 = aClass._class ("Inner");
    final JDefinedClass daInnerInner = daInner1._class ("InnerInner");
    final JDefinedClass daInner2 = aClass._class ("DaTestClassInner");
    final JDefinedClass daInner2Inner = daInner2._class ("Inner2");
    assertSame (daInner2Inner, daInner2.getInnerClass ("Inner2"));
    assertNull (daInner2.getInnerClass ("Inner3"));

    assertEquals ("Inner", daInner1.name ());
    assertEquals ("org.test.DaTestClass.Inner", daInner1.fullName ());
    assertEquals ("org.test.DaTestClass$Inner", daInner1.binaryName ());

    assertEquals ("InnerInner", daInnerInner.name ());
    assertEquals ("org.test.DaTestClass.Inner.InnerInner", daInnerInner.fullName ());
    assertEquals ("org.test.DaTestClass$Inner$InnerInner", daInnerInner.binaryName ());

    aClass.method (JMod.PUBLIC, daInner1, "getInner");
    aClass.method (JMod.PUBLIC, daInnerInner, "getInnerInner");
    aClass.method (JMod.PUBLIC, daInner2, "getInner2");
    aClass.method (JMod.PUBLIC, daInner2Inner, "getInner2Inner");

    final JDefinedClass otherClass = cm._class ("org.test.OtherClass");
    otherClass.method (JMod.PUBLIC, daInner1, "getInner");
    otherClass.method (JMod.PUBLIC, daInnerInner, "getInnerInner");
    otherClass.method (JMod.PUBLIC, daInner2Inner, "getInner2Inner");
    otherClass.method (JMod.PUBLIC, aClass, "getOuter");

    CodeModelTestsHelper.parseCodeModel (cm);
    if (false)
      CodeModelTestsHelper.compileCodeModel (cm);
  }
}
