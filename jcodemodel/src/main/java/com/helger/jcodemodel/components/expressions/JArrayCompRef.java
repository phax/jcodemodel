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
package com.helger.jcodemodel.components.expressions;

import static com.helger.jcodemodel.util.JCHashCodeGenerator.getHashCode;

import org.jspecify.annotations.NonNull;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.IJAssignmentTarget;
import com.helger.jcodemodel.components.IJExpression;
import com.helger.jcodemodel.components.expressions.JOp.EPrecedence;
import com.helger.jcodemodel.components.expressions.JOp.ESide;

/**
 * array component reference.
 */
public class JArrayCompRef implements IJAssignmentTarget
{
  /**
   * JArray expression upon which this component will be accessed.
   */
  private final IJExpression m_aArray;

  /**
   * Integer expression representing index of the component
   */
  private final IJExpression m_aIndex;

  /**
   * JArray component reference constructor given an array expression and index.
   *
   * @param aArray
   *        JExpression for the array upon which the component will be accessed,
   * @param aIndex
   *        JExpression for index of component to access
   */
  protected JArrayCompRef (@NonNull final IJExpression aArray, @NonNull final IJExpression aIndex)
  {
    ValueEnforcer.notNull (aArray, "Array");
    ValueEnforcer.notNull (aIndex, "Index");
    m_aArray = aArray;
    m_aIndex = aIndex;
  }

  @NonNull
  public IJExpression array ()
  {
    return m_aArray;
  }

  @NonNull
  public IJExpression index ()
  {
    return m_aIndex;
  }

  public void generate (@NonNull final IJFormatter f)
  {
    // The index is enclosed by "[" and "]" and can therefore never become ambiguous
    final boolean bParentheses = JOp.needsParentheses (f.settings ().parentheses.global,
                                                       EPrecedence.DEREF,
                                                       m_aArray.operatorPrecedence (),
                                                       ESide.LEFT);

    if (bParentheses)
      f.print ('(');
    f.generable (m_aArray);
    if (bParentheses)
      f.print (')');
    f.print ('[').generable (m_aIndex).print (']');
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || getClass () != o.getClass ())
      return false;
    final JArrayCompRef rhs = (JArrayCompRef) o;
    return EqualsHelper.equals (m_aArray, rhs.m_aArray) && EqualsHelper.equals (m_aIndex, rhs.m_aIndex);
  }

  @Override
  public int hashCode ()
  {
    return getHashCode (this, m_aArray, m_aIndex);
  }

  @Override
  @NonNull
  public EPrecedence operatorPrecedence ()
  {
    return EPrecedence.DEREF;
  }
}
