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
package com.helger.jcodemodel.components.variables;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JJavaName;
import com.helger.jcodemodel.components.*;
import com.helger.jcodemodel.components.expressions.IJAssignmentTarget;
import com.helger.jcodemodel.components.expressions.JLambdaMethodRef;
import com.helger.jcodemodel.components.modifiers.EMod;
import com.helger.jcodemodel.components.modifiers.IJModified;
import com.helger.jcodemodel.components.modifiers.JMods;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;

/**
 * Variables and fields.
 */
public class JVar implements IJAssignmentTarget, IJDeclaration, IJAnnotatable, IJModified
{
  /**
   * Modifiers.
   */
  private final JMods m_aMods;

  /**
   * Type of the variable. When set to null, use "var" instead.
   */
  private AbstractJTypeUse m_aType;

  /**
   * Name of the variable
   */
  private String m_sName;

  /**
   * Initialization of the variable in its declaration
   */
  private IVariableInitializer m_aInitExpr;

  /**
   * Annotations on this variable. Lazily created.
   */
  private List <JAnnotationUse> m_aAnnotations;

  /**
   * JVar constructor
   *
   * @param aMods
   *        Modifiers to use
   * @param aType
   *        Data type of this variable, or <code>null</code> to use var.
   * @param sName
   *        Name of this variable
   * @param aInitExpr
   *        Value to initialize this variable to
   */
  public JVar (@NonNull final JMods aMods,
               @Nullable final AbstractJTypeUse aType,
               @NonNull final String sName,
               @Nullable final IVariableInitializer aInitExpr)
  {
    ValueEnforcer.isTrue (JJavaName.isJavaIdentifier (sName), () -> "Illegal variable name '" + sName + "'");
    m_aMods = aMods;
    m_aType = aType;
    m_sName = sName;
    m_aInitExpr = aInitExpr;
  }

  /**
   * Initialize this variable
   *
   * @param aInitExpr
   *        Expression to be used to initialize this field
   * @return this for chaining
   */
  @NonNull
  public JVar init (@Nullable final IJExpression aInitExpr)
  {
    m_aInitExpr = aInitExpr;
    return this;
  }

  /**
   * @return The init expression. May be <code>null</code>.
   */
  @Nullable
  public IVariableInitializer init ()
  {
    return m_aInitExpr;
  }

  /**
   * Get the name of this variable
   *
   * @return Name of the variable
   */
  @NonNull
  public String name ()
  {
    return m_sName;
  }

  /**
   * Changes the name of this variable.
   *
   * @param sName
   *        New name of the variable
   */
  public void name (@NonNull final String sName)
  {
    ValueEnforcer.isTrue (JJavaName.isJavaIdentifier (sName), () -> "Illegal variable name '" + sName + "'");
    m_sName = sName;
  }

  /**
   * @return the type of this variable, or null if the variable type is inferred.
   */
  @Nullable
  public AbstractJTypeUse type ()
  {
    return m_aType;
  }

  /**
   * Sets the type of this variable.
   *
   * @param aNewType
   *        must not be null.
   * @return the old type value. May be <code>null</code> if "var" is used
   */
  @Nullable
  public AbstractJTypeUse type (@Nullable final AbstractJTypeUse aNewType)
  {
    final AbstractJTypeUse aOldType = m_aType;
    m_aType = aNewType;
    return aOldType;
  }

  /**
   * @return the current modifiers of this method. Always return non-null valid object.
   */
  @NonNull
  public JMods mods ()
  {
    return m_aMods;
  }

  @NonNull
  public List <JAnnotationUse> getAnnotations ()
  {
    return m_aAnnotations == null ? Collections.emptyList () : m_aAnnotations;
  }

  /**
   * Adds an annotation to this variable.
   *
   * @param aClazz
   *        The annotation class to annotate the field with
   * @return New {@link JAnnotationUse}
   */
  @Override
  @NonNull
  public JAnnotationUse annotate (@NonNull final AbstractReferenceUse aClazz)
  {
    if (m_aAnnotations == null)
    {
      m_aAnnotations = new ArrayList <> ();
    }
    final JAnnotationUse a = new JAnnotationUse (aClazz);
    m_aAnnotations.add (a);
    return a;
  }

  /**
   * Adds an annotation to this variable.
   *
   * @param aClazz
   *        The annotation class to annotate the field with
   * @return New {@link JAnnotationUse}
   */
  @Override
  @NonNull
  public JAnnotationUse annotate (@NonNull final Class <? extends Annotation> aClazz)
  {
    if (m_aType == null)
    {
      throw new UnsupportedOperationException ("can't reference class " +
                                               aClazz.getCanonicalName () +
                                               " without a JCM owner, use JVar::annotate(AbstractJClass) instead");
    }
    return annotate (m_aType.owner ().ref (aClazz));
  }

  @NonNull
  public List <JAnnotationUse> annotationsMutable ()
  {
    if (m_aAnnotations == null)
    {
      m_aAnnotations = new ArrayList <> ();
    }
    return m_aAnnotations;
  }

  @Override
  @NonNull
  public List <JAnnotationUse> annotations ()
  {
    return Collections.unmodifiableList (annotationsMutable ());
  }

  protected boolean isAnnotated ()
  {
    return m_aAnnotations != null;
  }

  public void bind (@NonNull final IJFormatter f)
  {
    if (m_aType == null && m_aInitExpr == null)
    {
      throw new IllegalStateException ("can't declare a variable with no type and no init");
    }

    if (m_aAnnotations != null)
    {
      // TODO use the new JfieldVar instead, later, once the base one is abstract.
      final boolean bNewLine = this instanceof JFieldVar;
      for (final JAnnotationUse annotation : m_aAnnotations)
      {
        f.generable (annotation);
        if (bNewLine)
        {
          f.newline ();
        }
        else
        {
          f.print (' ');
        }
      }
    }
    f.generable (m_aMods);
    if (m_aType != null)
    {
      f.generable (m_aType);
    }
    else
    {
      f.print ("var");
    }
    f.id (m_sName);
    if (m_aInitExpr != null)
    {
      f.print ('=').generable (m_aInitExpr);
    }
  }

  public void declare (@NonNull final IJFormatter f)
  {
    f.var (this).print (';').newline ();
  }

  @Override
  public void generate (@NonNull final IJFormatter f)
  {
    f.id (m_sName);
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
    {
      return true;
    }
    if (o == null || getClass () != o.getClass ())
    {
      return false;
    }
    final JVar rhs = (JVar) o;
    return EqualsHelper.equals (m_sName, rhs.m_sName);
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).append (m_sName).getHashCode ();
  }

  @Override
  public JVar emod (final EMod emod, final EMod... emods)
  {
    mods ().emod (EMod.ALLOWED_VAR, emod, emods);
    return this;
  }

  @Override
  public JVar removeEMod (final EMod... emods)
  {
    mods ().removeEMod (emods);
    return this;
  }

  @Override
  public Set <EMod> emods ()
  {
    return mods ().emods ();
  }

  @Override
  public boolean isEMod (final EMod... emods)
  {
    return mods ().isEMod (emods);
  }

  /// the separator when several jvars are declared at one.
  public String separator ()
  {
    return ";";
  }

  /// @return `this::sMethod`
  public JLambdaMethodRef methodRef (@NonNull final String sMethod)
  {
    return new JLambdaMethodRef (this, sMethod);
  }

  /// @return `this::aMethod`
  public JLambdaMethodRef methodRef (@NonNull final JMethod aMethod)
  {
    return new JLambdaMethodRef (this, aMethod);
  }
}
