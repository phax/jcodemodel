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

import java.lang.reflect.Modifier;
import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.IJDeclaration;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.util.JCNameUtilities;

/**
 * References to existing classes.
 * <p>
 * Instances of this class are kept in a pool so that they are shared. There is one pool for each
 * {@link JCodeModel} object.
 * <p>
 * It is impossible to cache JReferencedClass globally only because there is the
 * <code>_package()</code> method, which obtains the owner {@link JPackage} object, which is scoped
 * to JCodeModel.
 */
public class JClassUse extends AbstractReferenceUse implements IJDeclaration
{
  private final Class <?> m_aClass;

  // Cached status vars
  private transient boolean m_bResolvedPrimitive = false;
  private transient JPrimitiveUse m_aPrimitiveType;

  public JClassUse (@NonNull final JCodeModel aOwner, @NonNull final Class <?> aClass)
  {
    super (aOwner);
    m_aClass = aClass;
    assert !m_aClass.isArray ();
  }

  @NonNull
  public Class <?> getReferencedClass ()
  {
    return m_aClass;
  }

  @Override
  @NonNull
  public String name ()
  {
    return m_aClass.getSimpleName ();
  }

  @Override
  @NonNull
  public String fullName ()
  {
    return JCNameUtilities.getFullName (m_aClass);
  }

  @Override
  @NonNull
  public String binaryName ()
  {
    return m_aClass.getName ();
  }

  @Override
  @Nullable
  public AbstractReferenceUse outer ()
  {
    final Class <?> p = m_aClass.getDeclaringClass ();
    if (p == null)
      return null;
    return owner ().ref (p);
  }

  @Override
  @NonNull
  public JPackage _package ()
  {
    final String name = fullName ();

    // this type is array
    if (name.indexOf ('[') != -1)
      return owner ().rootPackage ();

    // other normal case
    final int idx = name.lastIndexOf (JPackage.SEPARATOR);
    if (idx < 0)
      return owner ().rootPackage ();
    return owner ()._package (name.substring (0, idx));
  }

  @Override
  @Nullable
  public AbstractReferenceUse _extends ()
  {
    final Class <?> sp = m_aClass.getSuperclass ();
    if (sp == null)
    {
      if (isInterface ())
        return owner ().ref (Object.class);
      return null;
    }
    return owner ().ref (sp);
  }

  @Override
  @NonNull
  public Iterator <AbstractReferenceUse> _implements ()
  {
    final Class <?> [] aInterfaces = m_aClass.getInterfaces ();
    return new Iterator <> ()
    {
      private int m_nIdx = 0;

      @Override
      public boolean hasNext ()
      {
        return m_nIdx < aInterfaces.length;
      }

      @Override
      @NonNull
      public AbstractReferenceUse next ()
      {
        return owner ().ref (aInterfaces[m_nIdx++]);
      }

      @Override
      public void remove ()
      {
        throw new UnsupportedOperationException ();
      }
    };
  }

  @Override
  public boolean isInterface ()
  {
    return m_aClass.isInterface ();
  }

  @Override
  public boolean isAbstract ()
  {
    return Modifier.isAbstract (m_aClass.getModifiers ());
  }

  @Override
  @Nullable
  public final JPrimitiveUse getPrimitiveType ()
  {
    // Resolve only once
    if (!m_bResolvedPrimitive)
    {
      final Class <?> v = JCodeModel.boxToPrimitive (m_aClass);
      if (v != null)
        m_aPrimitiveType = AbstractJTypeUse.parse (owner (), v.getName ());
      else
        m_aPrimitiveType = null;
      m_bResolvedPrimitive = true;
    }
    return m_aPrimitiveType;
  }

  @Override
  public void declare (final IJFormatter f)
  {
    // Nothing to do here...
  }

  @Override
  @NonNull
  public JUseVar [] typeParams ()
  {
    // TODO: does JDK 1.5 reflection provides these information?
    return super.typeParams ();
  }

  @Override
  @NonNull
  protected AbstractReferenceUse substituteParams (@NonNull final JUseVar [] aVariables,
                                             @NonNull final List <? extends AbstractReferenceUse> aBindings)
  {
    // TODO: does JDK 1.5 reflection provides these information?
    return this;
  }
}
