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

import java.util.Iterator;

import org.junit.Test;

import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.defined.JAnonymousClass;
import com.helger.jcodemodel.components.types.defined.JClass;
import com.helger.jcodemodel.util.CodeModelTestsHelper;

/**
 * @author Kohsuke Kawaguchi (kohsuke.kawaguchi@sun.com)
 */
public final class AnonymousClassFuncTest
{
  @Test
  public void testBasic () throws Exception
  {
    final JCodeModel cm = JCodeModel.createUnified ();
    final JClass cls = cm._class ("Test");
    final JMethod m = cls.method (JMod.PUBLIC, cm.VOID, "foo");

    final JAnonymousClass c = cm.anonymousClass (cm.ref (Iterator.class).narrow (Double.class));
    c.method (JMod.PUBLIC, cm.ref (Double.class), "next").body ()._return (JExpr._null ());
    c.method (JMod.PUBLIC, cm.BOOLEAN, "hasNext").body ()._return (JExpr.FALSE);
    c.field (JMod.PRIVATE, cm.DOUBLE, "y");
    m.body ().decl (cm.ref (Object.class), "x", JExpr._new (c));

    assertEquals ("java.util.Iterator<java.lang.Double>", c.fullName ());
    // Incorrect! Should be Test$1!
    assertEquals ("java.util.Iterator<java.lang.Double>", c.binaryName ());

    CodeModelTestsHelper.parseCodeModel (cm);
    CodeModelTestsHelper.compileCodeModel (cm);
  }
}
