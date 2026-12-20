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
package com.helger.jcodemodel.components;

import static com.helger.jcodemodel.util.JCHashCodeGenerator.getHashCode;

import org.jspecify.annotations.NonNull;

import com.helger.base.equals.EqualsHelper;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.JOp.EPrecedence;
import com.helger.jcodemodel.components.literals.AIntegerRepresented;
import com.helger.jcodemodel.components.literals.IntegerRepresentation;

/**
 * A special atom for long values
 */
public class JAtomLong extends AIntegerRepresented <JAtomLong> implements IJExpression
{

  private final long m_nValue;

  protected JAtomLong (final long nWhat)
  {
    m_nValue = nWhat;
  }

  public JAtomLong (final long nWhat, IntegerRepresentation representation)
  {
    m_nValue = nWhat;
    representation (representation);
  }

  public long what ()
  {
    return m_nValue;
  }

  public void generate (@NonNull final IJFormatter f)
  {
    f.print (representation ().base ().format (m_nValue, new StringBuilder (), representation ()).toString ());
  }

  @Override
  @NonNull
  public EPrecedence operatorPrecedence ()
  {
    // A negative value is printed with a leading "-" and an explicit positive sign with a leading
    // "+", so the literal is textually a unary expression and not a plain token. JLS 15.16 forbids
    // such an operand for a cast to a reference type - "(Long) -1L" would be parsed as a
    // subtraction - and "-1L.toString ()" is not a valid dereference either
    return m_nValue < 0 || representation ().positiveSign () ? EPrecedence.UNARY : EPrecedence.TOKEN;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || getClass () != o.getClass ())
      return false;
    final JAtomLong rhs = (JAtomLong) o;
    return EqualsHelper.equals (m_nValue, rhs.m_nValue);
  }

  @Override
  public int hashCode ()
  {
    return getHashCode (this, Long.valueOf (m_nValue));
  }
}
