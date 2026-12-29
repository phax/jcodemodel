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

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.IJClassContainer;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.types.EClassType;
import com.helger.jcodemodel.components.types.defined.AbstractJClassContainer;
import com.helger.jcodemodel.exceptions.JClassAlreadyExistsException;
import com.helger.jcodemodel.exceptions.JCodeModelException;

/**
 * A special {@link AbstractReferenceUse} that represents an unknown class (except its name.)
 *
 * @author Kohsuke Kawaguchi
 * @see JCodeModel#directClass(String)
 */
public class JDirectUse extends AbstractReferenceUse implements IJClassContainer <JDirectUse>
{
  private final String m_sFullName;

  /**
   * Name of this class. <code>null</code> if anonymous.
   */
  private final String m_sName;

  /**
   * If this is a package-member class, this is {@link JPackage}. If this is a nested class, this is
   * {@link AbstractJClassContainer}. If this is an anonymous class, this constructor shouldn't be
   * used.
   */
  private final IJClassContainer <?> m_aOuter;

  /**
   * Default value is class or interface or annotationTypeDeclaration or enum
   */
  private final EClassType m_eClassType;

  /**
   * Nested classes as a map from name to a defined class. The name is all capitalized in a case
   * sensitive file system to avoid conflicts. Lazily created to save footprint.
   */
  protected Map <String, JDirectUse> m_aClasses;

  public JDirectUse (@NonNull final JCodeModel aOwner,
                          @Nullable final IJClassContainer <?> aOuter,
                          @NonNull final EClassType eClassType,
                          @NonNull final String sFullName)
  {
    super (aOwner);
    m_aOuter = aOuter;
    m_eClassType = eClassType;
    m_sName = _getName (sFullName);
    m_sFullName = sFullName;
  }

  @NonNull
  private static String _getName (@NonNull final String sFullName)
  {
    final int nLast = sFullName.lastIndexOf ('.');
    if (nLast < 0)
      return sFullName;
    return sFullName.substring (nLast + 1);
  }

  @NonNull
  public final IJClassContainer <?> parentContainer ()
  {
    return m_aOuter;
  }

  public final JPackage getPackage ()
  {
    return parentContainer ().getPackage ();
  }

  @Override
  @Nullable
  public final AbstractReferenceUse outer ()
  {
    if (m_aOuter != null && m_aOuter.isClass ())
      return (AbstractReferenceUse) m_aOuter;
    return null;
  }

  @NonNull
  public final EClassType getClassType ()
  {
    return m_eClassType;
  }

  @Override
  public final boolean isInterface ()
  {
    return m_eClassType == EClassType.INTERFACE;
  }

  /**
   * This method indicates if the interface is an annotationTypeDeclaration
   *
   * @return <code>true</code> if this an annotation type declaration
   */
  public final boolean isAnnotationTypeDeclaration ()
  {
    return m_eClassType == EClassType.ANNOTATION_TYPE_DECL;
  }

  @Override
  @NonNull
  public String name ()
  {
    return m_sName;
  }

  /**
   * Gets the fully qualified name of this class.
   */
  @Override
  @NonNull
  public String fullName ()
  {
    if (parentContainer () instanceof AbstractReferenceUse aru)
      return aru.fullName () + '.' + m_sFullName;

    // The fully qualified name was already provided in the ctor
    return m_sFullName;
  }

  @Override
  @NonNull
  public JPackage _package ()
  {
    final IJClassContainer <?> aOuter = parentContainer ();
    if (aOuter instanceof AbstractReferenceUse aru)
      return aru._package ();
    if (aOuter instanceof JPackage jp)
      return jp;

    // No package present - use name based analysis
    final String sFullName = fullName ();
    final int i = sFullName.lastIndexOf (JPackage.SEPARATOR);
    if (i >= 0)
      return owner ()._package (sFullName.substring (0, i));
    return owner ().rootPackage ();
  }

  @Override
  @NonNull
  public AbstractReferenceUse _extends ()
  {
    return owner ().ref (Object.class);
  }

  @Override
  @NonNull
  public Iterator <AbstractReferenceUse> _implements ()
  {
    return Collections.<AbstractReferenceUse> emptyList ().iterator ();
  }

  @Override
  public boolean isAbstract ()
  {
    return false;
  }

  @Override
  @NonNull
  protected AbstractReferenceUse substituteParams (final JUseVar [] aVariables,
                                             final List <? extends AbstractReferenceUse> aBindings)
  {
    return this;
  }

  @NonNull
  protected JDirectUse createInnerClass (final int nMods, final EClassType eClassType, final String sName)
  {
    return new JDirectUse (owner (), this, eClassType, sName);
  }

  public final boolean isClass ()
  {
    return true;
  }

  public final boolean isPackage ()
  {
    return false;
  }

  @NonNull
  public final JDirectUse _class (final int nMods, @NonNull final String sName, @NonNull final EClassType eClassType)
                                                                                                                     throws JCodeModelException
  {
    final String sRealName;
    if (owner ().getFileSystemConvention ().isCaseSensistive ())
      sRealName = sName;
    else
      sRealName = sName.toUpperCase (Locale.ROOT);

    // Existing class?
    if (m_aClasses != null)
    {
      final JDirectUse aExistingClass = m_aClasses.get (sRealName);
      if (aExistingClass != null)
        throw new JClassAlreadyExistsException (aExistingClass);
    }
    else
      m_aClasses = new TreeMap <> ();

    // Create and add inner class
    final JDirectUse c = createInnerClass (nMods, eClassType, sName);
    m_aClasses.put (sRealName, c);
    return c;
  }

  /**
   * Returns an iterator that walks the nested classes defined in this class. Don't modify the
   * returned collection!
   */
  @NonNull
  public final Collection <JDirectUse> classes ()
  {
    if (m_aClasses == null)
      return Collections.emptyList ();
    return m_aClasses.values ();
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;

    if (o == null || !getClass ().equals (o.getClass ()))
      return false;

    final JDirectUse rhs = (JDirectUse) o;
    return m_sFullName.equals (rhs.m_sFullName);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_sFullName).getHashCode ();
  }
}
