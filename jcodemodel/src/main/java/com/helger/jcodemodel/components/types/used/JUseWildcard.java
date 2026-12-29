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

import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.EWildcardBoundMode;
import com.helger.jcodemodel.components.JPackage;

/**
 * Represents a wildcard type like "? extends Foo" or "? super Foo".
 * <p>
 * Instances of this class can be obtained from {@link AbstractReferenceUse#wildcard(EWildcardBoundMode)}
 * <p>
 * Our modeling of types are starting to look really ugly. ideally it should have been done somewhat
 * like APT, but it's too late now.
 *
 * @author Kohsuke Kawaguchi
 */
public class JUseWildcard extends AbstractReferenceUse
{
  private final AbstractReferenceUse m_aBoundClass;
  private final EWildcardBoundMode m_eBoundMode;

  protected JUseWildcard (@NonNull final AbstractReferenceUse aBoundClass, @NonNull final EWildcardBoundMode eBoundMode)
  {
    super (aBoundClass.owner ());
    ValueEnforcer.notNull (eBoundMode, "BoundMode");
    m_aBoundClass = aBoundClass;
    m_eBoundMode = eBoundMode;
  }

  @NonNull
  public AbstractReferenceUse bound ()
  {
    return m_aBoundClass;
  }

  @NonNull
  @Override
  public AbstractJTypeUse declarable ()
  {
    return m_aBoundClass;
  }

  @Override
  public boolean containsTypeVar (@Nullable final JUseVar aVar)
  {
    return m_aBoundClass.containsTypeVar (aVar);
  }

  @NonNull
  public EWildcardBoundMode boundMode ()
  {
    return m_eBoundMode;
  }

  @Override
  @NonNull
  public String name ()
  {
    return m_eBoundMode.declarationTokens () + m_aBoundClass.name ();
  }

  @Override
  @NonNull
  public String fullName ()
  {
    return m_eBoundMode.declarationTokens () + m_aBoundClass.fullName ();
  }

  @Override
  @Nullable
  public JPackage _package ()
  {
    return null;
  }

  /**
   * Returns the class bound of this variable.
   * <p>
   * If no bound is given, this method returns {@link Object}.
   */

  @Override
  public AbstractReferenceUse _extends ()
  {
    return m_eBoundMode == EWildcardBoundMode.EXTENDS ? m_aBoundClass : _package ().owner ().ref (Object.class);
  }

  /**
   * Returns the interface bounds of this variable.
   */
  @Override
  @NonNull
  public Iterator <AbstractReferenceUse> _implements ()
  {
    return m_aBoundClass._implements ();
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
  public boolean isError ()
  {
    return m_aBoundClass.isError ();
  }

  @Override
  @NonNull
  protected AbstractReferenceUse substituteParams (@NonNull final JUseVar [] aVariables,
                                             @NonNull final List <? extends AbstractReferenceUse> aBindings)
  {
    final AbstractReferenceUse nb = m_aBoundClass.substituteParams (aVariables, aBindings);
    if (nb == m_aBoundClass)
      return this;
    return new JUseWildcard (nb, EWildcardBoundMode.EXTENDS);
  }

  @Override
  public void generate (@NonNull final IJFormatter f)
  {
    if (m_aBoundClass._extends () == null)
    {
      // instead of "? extends Object" or "? super Object"
      f.print ("?");
    }
    else
      f.print (m_eBoundMode.declarationTokens ()).generable (m_aBoundClass);
  }
}
