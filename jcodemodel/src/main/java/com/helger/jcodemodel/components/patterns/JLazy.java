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
package com.helger.jcodemodel.components.patterns;

import java.util.EnumSet;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.JJavaName;
import com.helger.jcodemodel.components.*;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.expressions.JFieldRef;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.modifiers.JMods;
import com.helger.jcodemodel.components.statements.JBlock;
import com.helger.jcodemodel.components.types.AbstractJClass;
import com.helger.jcodemodel.components.types.EClassType;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.components.variables.JFieldVar;
import com.helger.jcodemodel.components.variables.JVar;

/// Create an expression initialized at most once from another expression.
///
/// For example, you want `getString()` to cache the result of the method `String
/// longMethod() ` , then check that thjs value if ≥ 5:
/// ```java
/// var lazy = new JLazy(myJDefinedClass, String.class, "getString")
///    .static()
///    .init(Jexpr.invoke("longMethod"));
/// lazy.expr().ge(5);
///
/// ```
///
/// Upon creation, this class adds itself in the target [JDefinedClass] as an
/// extra declaration
///
public class JLazy implements IJDeclaration, IJOwned
{
  /// the class this is inserted into.
  private final JDefinedClass m_aClazz;

  private final AbstractJClass m_aExpressionType;

  /// the name of the method to call
  private final String m_sMethodName;

  /// the expression to call the lazy init, typically the method name
  private final IJExpressionStatement m_aExpr;

  /// when static, the field and methods are made static
  private boolean m_bStatic = false;

  /// when synchronized (default), the init is synchronized to avoid
  /// multiple calls.
  private boolean m_bSync = true;

  /// initialization of the value
  private IJExpression m_aInit;

  private static final String GETTER_PREFIX = "get";

  @Nullable
  public
  static String extractFieldName (@Nullable final String methodName)
  {
    if (methodName == null)
      return methodName;

    String sMethodName = methodName.trim ();
    if (sMethodName.isEmpty ())
      return methodName;

    if (sMethodName.startsWith (GETTER_PREFIX) && (sMethodName.length () > GETTER_PREFIX.length ()))
    {
      sMethodName = Character.toString (Character.toLowerCase (sMethodName.charAt (GETTER_PREFIX.length ()))) +
                    sMethodName.substring (GETTER_PREFIX.length () + 1);
    }
    if (!JJavaName.isJavaIdentifier (sMethodName))
    {
      sMethodName = "_" + sMethodName;
    }
    return sMethodName;
  }

  private static final EnumSet <EClassType> ALLOWED_CLASS_TYPES = EnumSet.of (EClassType.CLASS, EClassType.ENUM);

  public JLazy (final JDefinedClass clazz, final AbstractJClass expressionType, final String methodName)
  {
    ValueEnforcer.isTrue (JJavaName.isJavaIdentifier (methodName), () -> "Illegal variable name '" + methodName + "'");
    ValueEnforcer.isTrue (ALLOWED_CLASS_TYPES.contains (clazz.getClassType ()),
                          () -> "Can only apply lazy pattern to class type " + ALLOWED_CLASS_TYPES);
    m_aClazz = clazz;
    m_aExpressionType = expressionType;
    m_sMethodName = methodName;
    m_aExpr = JExpr.invoke (methodName);
    clazz.getExtraDeclarations ().add (this);
  }

  public JLazy (final JDefinedClass clazz, final Class <?> expressionType, final String methodName)
  {
    this (clazz, clazz.owner ().ref (expressionType), methodName);
  }

  @Override
  public @NonNull JCodeModel owner ()
  {
    return m_aClazz.owner ();
  }

  public IJExpression expr ()
  {
    return m_aExpr;
  }

  /// @return this for chaining
  public JLazy _static ()
  {
    return _static (true);
  }

  /// @return this for chaining
  public JLazy _static (final boolean value)
  {
    m_bStatic = value;
    return this;
  }

  public boolean isStatic ()
  {
    return m_bStatic;
  }

  /// @return this for chaining
  public JLazy sync (final boolean value)
  {
    m_bSync = value;
    return this;
  }

  /// @return this for chaining
  public JLazy async ()
  {
    return sync (false);
  }

  public boolean sync ()
  {
    return m_bSync;
  }

  /// @return this for chaining
  public JLazy init (final IJExpression value)
  {
    m_aInit = value;
    return this;
  }

  public IJExpression init ()
  {
    return m_aInit;
  }

  @Override
  public String toString ()
  {
    return "lazy init " + m_sMethodName;
  }

  @Override
  public void declare (@NonNull final IJFormatter f)
  {
    if (m_aInit == null)
      throw new NullPointerException ("init of " + this + " is null");

    int fieldMods = JMod.PRIVATE | JMod.VOLATILE;
    if (m_bStatic)
    {
      fieldMods |= JMod.STATIC;
    }
    final JFieldVar jfv = new JFieldVar (m_aClazz,
                                         JMods.forField (fieldMods),
                                         m_aExpressionType,
                                         extractFieldName (m_sMethodName),
                                         null);
    f.declaration (jfv);
    f.newline ();
    final JFieldRef fieldRef = m_bStatic ? m_aClazz.staticRef (jfv) : JExpr.refthis (jfv);

    int methodMods = JMod.PUBLIC;
    if (m_bStatic)
    {
      methodMods |= JMod.STATIC;
    }
    final JMethod jm = new JMethod (m_aClazz, methodMods, m_aExpressionType, m_sMethodName);
    final JBlock methodBody = jm.body ();
    final JVar jv = methodBody.decl (m_aExpressionType, "ret").init (fieldRef);
    JBlock initBlock = methodBody._if (jv.eqNull ())._then ();
    if (m_bSync)
    {
      initBlock = initBlock.synchronizedBlock (m_bStatic ? m_aClazz.dotclass () : JExpr._this ()).body ();
    }
    initBlock.assign (jv, fieldRef);
    initBlock._if (jv.eqNull ())._then ().assign (jv, m_aInit).assign (fieldRef, jv);
    methodBody._return (jv);

    f.declaration (jm);
  }
}
