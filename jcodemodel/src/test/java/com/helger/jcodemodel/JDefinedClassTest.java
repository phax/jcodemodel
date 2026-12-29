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

import static org.junit.Assert.assertNotNull;

import org.junit.Assert;
import org.junit.Test;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.InitializerDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.expressions.JFieldRef;
import com.helger.jcodemodel.components.modifiers.EMod;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.components.variables.JFieldVar;
import com.helger.jcodemodel.components.variables.JVar;
import com.helger.jcodemodel.exceptions.JCodeModelException;
import com.helger.jcodemodel.util.CodeModelTestsHelper;

/**
 * Test class for class {@link JDefinedClass}.
 *
 * @author Philip Helger
 */
public final class JDefinedClassTest
{
  @Test
  public void testSimpleClassWithGetterAndSetter () throws JCodeModelException
  {
    final JCodeModel cm = new JCodeModel ();
    final JDefinedClass jClass = cm._package ("org.example")._class ("MyFirstClass");
    final JFieldVar jField = jClass.field (JMod.PRIVATE, String.class, "text");

    // getter
    final JMethod jGet = jClass.method (JMod.PUBLIC, String.class, "getText");
    jGet.body ()._return (jField);

    // setter
    final JMethod jSet = jClass.method (JMod.PUBLIC, cm.VOID, "setText");
    final JVar jParam = jSet.param (String.class, "text");
    jSet.body ().assign (JExpr._this ().ref (jField), jParam);

    CodeModelTestsHelper.parseCodeModel (cm);
    CodeModelTestsHelper.compileCodeModel (cm);
  }

  @Test
  public void testSimpleClassWithCtorGetterAndSetter () throws JCodeModelException
  {
    final JCodeModel cm = new JCodeModel ();
    final JDefinedClass jClass = cm._package ("org.example")._class ("MySecondClass");
    jClass.javadoc ().add ("This is my second class comment");
    jClass.javadoc ().addAuthor ().add ("JCodeModel authors");

    final JFieldVar jField = jClass.field (JMod.PRIVATE, String.class, "text");

    // Empty constructor
    JMethod jCtor = jClass.constructor (JMod.PUBLIC);
    jCtor.javadoc ().add ("This is a no-argument constructor");

    // Constructor with Parameter
    jCtor = jClass.constructor (JMod.PUBLIC);
    JVar jParam = jCtor.param (String.class, "text");
    jCtor.body ().assign (JExpr._this ().ref (jField), jParam);
    jCtor.javadoc ().add ("This is the constructor with a parameter");
    jCtor.javadoc ().addParam (jParam).add ("The new text to be set");

    // getter
    final JMethod jGet = jClass.method (JMod.PUBLIC, String.class, "getText");
    jGet.body ()._return (jField);
    jGet.javadoc ().add ("This is a getter");
    jGet.javadoc ().addReturn ().add ("The text value");

    // setter
    final JMethod jSet = jClass.method (JMod.PUBLIC, cm.VOID, "setText");
    jParam = jSet.param (String.class, "text");
    jSet.body ().assign (JExpr._this ().ref (jField), jParam);
    jSet.javadoc ().add ("This is a setter");
    jSet.javadoc ().addParam (jParam).add ("The new text to be set");

    CodeModelTestsHelper.parseCodeModel (cm);
    CodeModelTestsHelper.compileCodeModel (cm);
  }

  @Test
  public void testGeneratesInstanceInit () throws Exception
  {
    /**
     * <pre>
     * /-**
     * * Line 1
     * * Line 2
     * * Line 3
     * *-/
     * package myPackage;
     *
     * class MyClass
     * {
     * private String myField;
     *
     * {
     * this.myField = "myValue";
     * }
     * }
     * </pre>
     */

    final JCodeModel cm = new JCodeModel ();
    final JDefinedClass c = cm._package ("myPackage")._class (0, "MyClass");
    c.headerComment ().add ("Line 1\nLine 2\nLine 3");
    final JFieldVar myField = c.field (JMod.PRIVATE, String.class, "myField");
    c.instanceInit ().assign (JExpr._this ().ref (myField), JExpr.lit ("myValue"));

    final CompilationUnit aCU = CodeModelTestsHelper.parseAndGetSingleClassCodeModel (cm);
    final TypeDeclaration <?> typeDeclaration = aCU.getTypes ().get (0);
    final ClassOrInterfaceDeclaration classDeclaration = (ClassOrInterfaceDeclaration) typeDeclaration;
    final InitializerDeclaration initializerDeclaration = (InitializerDeclaration) classDeclaration.getMembers ()
                                                                                                   .get (1);
    assertNotNull (initializerDeclaration);
  }

  @Test
  public void testCallSuper () throws Exception
  {
    final JCodeModel cm = JCodeModel.createUnified ();

    // Base class
    final JDefinedClass c1 = cm._package ("myPackage")._class (0, "BaseClass");
    final JMethod con1 = c1.constructor (JMod.PUBLIC);
    final JVar p1 = con1.param (JMod.FINAL, cm.ref (String.class), "str");
    con1.body ()
        .add (new JFieldRef (cm.ref (System.class), "out").invoke ("println").arg (JExpr.lit ("Got ").plus (p1)));

    // Derived class
    final JDefinedClass c2 = cm._package ("myPackage")._class (0, "DerivedClass");
    c2._extends (c1);
    final JMethod con2 = c2.constructor (JMod.PUBLIC);
    con2.body ().add (JExpr.invokeSuper ().arg ("Test"));

    CodeModelTestsHelper.parseCodeModel (cm);
    CodeModelTestsHelper.compileCodeModel (cm);
  }

  @Test
  public void testEMods () throws JCodeModelException
  {
    final JCodeModel jcm = new JCodeModel ();
    final JDefinedClass jdc = jcm._class ("TestEModsClass");

    // basic set
    jdc.emod (EMod.SEALED, EMod.PUBLIC);
    Assert.assertTrue (jdc.isEMod (EMod.SEALED, EMod.PUBLIC));

    // remove exclusion
    jdc.emod (EMod.NONSEALED, EMod.PRIVATE);
    Assert.assertTrue (jdc.isEMod (EMod.NONSEALED, EMod.PRIVATE));
    Assert.assertFalse (jdc.isEMod (EMod.SEALED));
    Assert.assertFalse (jdc.isEMod (EMod.PUBLIC));

    // forbidden for class
    jdc.emod (EMod.TRANSIENT, EMod.VOLATILE);
    Assert.assertFalse (jdc.isEMod (EMod.TRANSIENT));
    Assert.assertFalse (jdc.isEMod (EMod.VOLATILE));
    // same previous check to ensure no change at all
    Assert.assertTrue (jdc.isEMod (EMod.NONSEALED, EMod.PRIVATE));

    // mixed mutual exclusion and forbidden
    jdc.emod (EMod.PUBLIC, EMod.TRANSIENT, EMod.PRIVATE, EMod.NONSEALED, EMod.SEALED);
    Assert.assertFalse (jdc.isEMod (EMod.TRANSIENT));
    Assert.assertTrue (jdc.isEMod (EMod.SEALED, EMod.PRIVATE));
  }

  @Test
  public void testTypeNameVar ()
  {
    final JCodeModel jcm = new JCodeModel ();
    Assert.assertThrows (IllegalArgumentException.class, () -> new JDefinedClass (jcm, JMod.NONE, "double"));
    Assert.assertThrows (IllegalArgumentException.class, () -> new JDefinedClass (jcm, JMod.NONE, "package"));
    Assert.assertThrows (IllegalArgumentException.class, () -> new JDefinedClass (jcm, JMod.NONE, "var"));
    new JDefinedClass (jcm, JMod.NONE, "Double");
    new JDefinedClass (jcm, JMod.NONE, "Package");
    new JDefinedClass (jcm, JMod.NONE, "Var");
  }
}
