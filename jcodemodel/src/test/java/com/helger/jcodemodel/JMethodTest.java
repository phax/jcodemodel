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
import static org.junit.Assert.assertSame;

import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.EMod;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.components.variables.JVar;
import com.helger.jcodemodel.exceptions.JCodeModelException;
import com.helger.jcodemodel.util.CodeModelTestsHelper;

/**
 * Test class for class {@link JMethod}.
 *
 * @author Philip Helger
 */
public final class JMethodTest
{
  @Test
  public void testBasic () throws Exception
  {
    final JCodeModel cm = JCodeModel.createUnified ();
    final JDefinedClass cls = cm._class ("Test");
    final JMethod m = cls.method (JMod.PUBLIC, cm.VOID, "foo");
    final JVar foo = m.param (String.class, "foo");
    m.body ().assign (foo, JExpr.lit ("bar"));

    assertEquals (1, m.params ().size ());
    assertSame (foo, m.params ().get (0));

    CodeModelTestsHelper.parseCodeModel (cm);
    CodeModelTestsHelper.compileCodeModel (cm);
  }

  @Test
  public void testEmods () throws JCodeModelException
  {
    JCodeModel jcm = new JCodeModel ();
    JDefinedClass jdc = jcm._class ("TestClass");
    JMethod jm = jdc.method (JMod.PUBLIC, jcm.VOID, "testmethod");
    Assert.assertTrue (jm.isEMod (EMod.PUBLIC));
    Assert.assertEquals (1, jm.emods ().size ());
    Assert.assertEquals (Set.of (EMod.PUBLIC), jm.emods ());

    // forbidden
    jm.emod (EMod.VOLATILE);
    jm.emod (EMod.NONSEALED);
    Assert.assertEquals (Set.of (EMod.PUBLIC), jm.emods ());

    // mutual exclusion
    jm.emod (EMod.PUBLIC, EMod.PROTECTED, EMod.PRIVATE);
    Assert.assertEquals (Set.of (EMod.PRIVATE), jm.emods ());

    // adding a new one
    jm.emod (EMod.STATIC);
    Assert.assertEquals (Set.of (EMod.PRIVATE, EMod.STATIC), jm.emods ());
  }
}
