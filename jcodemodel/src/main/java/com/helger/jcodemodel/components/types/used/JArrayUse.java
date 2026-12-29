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
package com.helger.jcodemodel.components.types.used;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.JPackage;

/**
 * Array class.
 *
 * @author Kohsuke Kawaguchi (kohsuke.kawaguchi@sun.com)
 */
public class JArrayUse extends AbstractReferenceUse
{
  // array component type
  private final AbstractJTypeUse m_aComponentType;

  public JArrayUse (@NonNull final JCodeModel aOwner, @NonNull final AbstractJTypeUse aComponentType)
  {
    super (aOwner);
    m_aComponentType = ValueEnforcer.notNull (aComponentType, "ComponentType");
  }

  @Override
  public boolean containsTypeVar (@Nullable final JUseVar aVar)
  {
    return m_aComponentType.containsTypeVar (aVar);
  }

  @Override
  @NonNull
  public String name ()
  {
    return m_aComponentType.name () + "[]";
  }

  @Override
  @NonNull
  public String fullName ()
  {
    return m_aComponentType.fullName () + "[]";
  }

  @Override
  @NonNull
  public String binaryName ()
  {
    return m_aComponentType.binaryName () + "[]";
  }

  @Override
  public void generate (final IJFormatter f)
  {
    f.generable (m_aComponentType).print ("[]");
  }

  @Override
  @NonNull
  public JPackage _package ()
  {
    return owner ().rootPackage ();
  }

  @Override
  public AbstractReferenceUse _extends ()
  {
    return owner ().ref (Object.class);
  }

  @Override
  public Iterator <AbstractReferenceUse> _implements ()
  {
    return Collections.<AbstractReferenceUse> emptyList ().iterator ();
  }

  @Override
  public boolean isInterface ()
  {
    return false;
  }

  @Override
  public boolean isAbstract ()
  {
    return false;
  }

  @Override
  public AbstractJTypeUse elementType ()
  {
    return m_aComponentType;
  }

  @Override
  public boolean isArray ()
  {
    return true;
  }

  @Override
  @NonNull
  protected AbstractReferenceUse substituteParams (final JUseVar [] aVariables,
                                             final List <? extends AbstractReferenceUse> aBindings)
  {
    if (m_aComponentType.isPrimitive ())
      return this;

    final AbstractReferenceUse c = ((AbstractReferenceUse) m_aComponentType).substituteParams (aVariables, aBindings);
    if (c == m_aComponentType)
      return this;

    return new JArrayUse (owner (), c);
  }

  //
  // Equality is based on value
  //

  @Override
  public boolean equals (final Object obj)
  {
    if (obj == this)
      return true;
    if (obj == null || !getClass ().equals (obj.getClass ()))
      return false;

    final JArrayUse rhs = (JArrayUse) obj;
    return m_aComponentType.equals (rhs.m_aComponentType);
  }

  @Override
  public int hashCode ()
  {
    return m_aComponentType.hashCode ();
  }
}
