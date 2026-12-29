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
package com.helger.jcodemodel.supplementary.issues;

import org.junit.Test;

import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.defined.JAnonymousClass;
import com.helger.jcodemodel.components.types.defined.JClass;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;
import com.helger.jcodemodel.components.variables.JFieldVar;
import com.helger.jcodemodel.supplementary.issues.issue31.MockFieldInstanceImpl;
import com.helger.jcodemodel.supplementary.issues.issue31.MockFieldInstanceImpl.ValueHolderInstanceImpl;
import com.helger.jcodemodel.util.CodeModelTestsHelper;
/**
 * Test for https://github.com/phax/jcodemodel/issues/31
 *
 * @author Philip Helger
 */
public final class Issue31FuncTest
{
  @Test
  public void test () throws Exception
  {
    final JCodeModel cm = JCodeModel.createUnified ();

    final AbstractReferenceUse jtype = cm.ref (String.class);
    final AbstractReferenceUse aspect = cm.directClass (ValueHolderInstanceImpl.class.getSimpleName ());
    final AbstractReferenceUse abstractFieldClass = cm.ref (MockFieldInstanceImpl.class).narrow (jtype);
    final JAnonymousClass basefield = cm.anonymousClass (abstractFieldClass);
    final JFieldVar apectfield = basefield.field (JMod.PRIVATE, aspect, "valueHolder");
    final JMethod initfield = basefield.method (JMod.PROTECTED, cm.VOID, "initialize");
    initfield.body ().assign (apectfield, JExpr._new (aspect).arg (jtype.dotclass ()).arg (JExpr._null ()));

    final JClass cls = cm._class (JMod.PUBLIC, "TestClass1Impl");
    final JMethod m = cls.method (JMod.PUBLIC, cm.VOID, "foo");
    m.body ().decl (abstractFieldClass, "_testField", JExpr._new (basefield));

    CodeModelTestsHelper.parseCodeModel (cm);
    // Won't do
    if (false)
      CodeModelTestsHelper.compileCodeModel (cm);
  }
}
