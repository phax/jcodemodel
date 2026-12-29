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

import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;

/**
 * Represents an annotation on a program element.
 *
 * @author Bhakti Mehta (bhakti.mehta@sun.com)
 */
public class JAnnotationUse extends AbstractJAnnotationValueOwned
{
  /**
   * The special parameter name that can be optimized away if used without any other parameter
   */
  public static final String SPECIAL_KEY_VALUE = "value";

  /**
   * The {@link Annotation} class
   */
  private final AbstractReferenceUse m_aAnnotationClass;

  /**
   * Map of member aValues.
   */
  private final Map <String, AbstractJAnnotationValue> m_aMemberValues = new LinkedHashMap <> ();

  public JAnnotationUse (@NonNull final AbstractReferenceUse aAnnotationClass)
  {
    m_aAnnotationClass = ValueEnforcer.notNull (aAnnotationClass, "AnnotationClass");
  }

  @NonNull
  public AbstractReferenceUse getAnnotationClass ()
  {
    return m_aAnnotationClass;
  }

  @NonNull
  public JCodeModel owner ()
  {
    return m_aAnnotationClass.owner ();
  }

  @NonNull
  public Map <String, AbstractJAnnotationValue> annotationMembersMutable ()
  {
    return m_aMemberValues;
  }

  @NonNull
  public Map <String, AbstractJAnnotationValue> getAnnotationMembers ()
  {
    return Collections.unmodifiableMap (annotationMembersMutable ());
  }

  public boolean hasAnnotationMembers ()
  {
    return !m_aMemberValues.isEmpty ();
  }

  @Nullable
  public AbstractJAnnotationValue getParam (@Nullable final String sName)
  {
    return m_aMemberValues.get (sName);
  }

  @SuppressWarnings ("unchecked")
  private static <T> T _castAnnotationArgument (@Nullable final AbstractJAnnotationValue aValue,
                                                @NonNull final Class <T> aClazz) throws ClassCastException
  {
    if (!aClazz.isArray ())
    {
      if (aValue == null)
        throw new ClassCastException ("Can't cast null annotation value to " + aClazz + " class");

      if (JAnnotationUse.class.isAssignableFrom (aClazz))
        return aClazz.cast (aValue);

      if (!(aValue instanceof JAnnotationStringValue))
        throw new ClassCastException ("Can't cast " + aValue + " annotation value to " + aClazz + " class");

      final JAnnotationStringValue aStringValue = (JAnnotationStringValue) aValue;
      return (T) aStringValue.nativeValue ();
    }

    // It's any array
    if (aValue == null)
      return (T) Array.newInstance (aClazz.getComponentType (), 0);

    final JAnnotationArrayMember jarray = (JAnnotationArrayMember) aValue;
    final Collection <AbstractJAnnotationValue> interfaceJArray = jarray.getAllAnnotations ();
    final Object [] result = (Object []) Array.newInstance (aClazz.getComponentType (), interfaceJArray.size ());
    final Iterator <AbstractJAnnotationValue> iterator = interfaceJArray.iterator ();
    for (int i = 0; iterator.hasNext (); i++)
    {
      result[i] = _castAnnotationArgument (iterator.next (), aClazz.getComponentType ());
    }
    return (T) result;
  }

  /**
   * Return annotation argument represented as required type. Return type is chosen to conform to
   * given klass argument.
   * <p>
   * For example, you can have annotation parameter named 'value' of type String.
   * <p>
   * You can write {@code getParam("value", String.class)} to get raw string-value. You can write
   * {@code getParam("value", AbstractJAnnotationValue.class)} to get AbstractJAnnotationValue for
   * this argument.
   * <p>
   * Arrays are supported as a result type.
   *
   * @param <T>
   *        return type
   * @param sName
   *        annotation parameter name
   * @param aClazz
   *        type to use as a return type
   * @return annotation argument represented as required type
   * @throws ClassCastException
   *         If the parameter is not of the specified type
   */
  @Nullable
  public <T> T getParam (@NonNull final String sName, @NonNull final Class <T> aClazz) throws ClassCastException
  {
    final AbstractJAnnotationValue value = getParam (sName);
    return _castAnnotationArgument (value, aClazz);
  }

  @Nullable
  public JAnnotationStringValue getConstantParam (@Nullable final String sName)
  {
    final AbstractJAnnotationValue aParam = getParam (sName);
    return aParam instanceof JAnnotationStringValue ? (JAnnotationStringValue) aParam : null;
  }

  @Nullable
  public IJExpression getConstantParamValue (@Nullable final String sName)
  {
    final JAnnotationStringValue aParam = getConstantParam (sName);
    return aParam != null ? aParam.value () : null;
  }

  @NonNull
  private JAnnotationUse _addValue (@NonNull final String sName,
                                    @NonNull final AbstractJAnnotationValue aAnnotationValue)
  {
    ValueEnforcer.notEmpty (sName, "Name");
    ValueEnforcer.notNull (aAnnotationValue, "AnnotationValue");

    // Use ordered map to keep the code generation the same on any JVM.
    // Lazily created.
    m_aMemberValues.put (sName, aAnnotationValue);

    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param bValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final boolean bValue)
  {
    return param (SPECIAL_KEY_VALUE, bValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param bValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final boolean bValue)
  {
    return _addValue (sName, wrap (bValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final boolean... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final byte nValue)
  {
    return param (SPECIAL_KEY_VALUE, nValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final byte nValue)
  {
    return _addValue (sName, wrap (nValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final byte... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param cValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final char cValue)
  {
    return param (SPECIAL_KEY_VALUE, cValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param cValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final char cValue)
  {
    return _addValue (sName, wrap (cValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final char... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param dValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final double dValue)
  {
    return param (SPECIAL_KEY_VALUE, dValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param dValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final double dValue)
  {
    return _addValue (sName, wrap (dValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final double... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param fValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final float fValue)
  {
    return param (SPECIAL_KEY_VALUE, fValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param fValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final float fValue)
  {
    return _addValue (sName, wrap (fValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final float... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final int nValue)
  {
    return param (SPECIAL_KEY_VALUE, nValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final int nValue)
  {
    return _addValue (sName, wrap (nValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final int... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final long nValue)
  {
    return param (SPECIAL_KEY_VALUE, nValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final long nValue)
  {
    return _addValue (sName, wrap (nValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final long... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (final short nValue)
  {
    return param (SPECIAL_KEY_VALUE, nValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param nValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, final short nValue)
  {
    return _addValue (sName, wrap (nValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final short... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param sValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sValue)
  {
    return param (SPECIAL_KEY_VALUE, sValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param sValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final String sValue)
  {
    return _addValue (sName, wrap (sValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final String... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final Enum <?> aValue)
  {
    return param (SPECIAL_KEY_VALUE, aValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final Enum <?> aValue)
  {
    return _addValue (sName, wrap (aValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final Enum <?>... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final JEnumConstant aValue)
  {
    return param (SPECIAL_KEY_VALUE, aValue);
  }

  /**
   * Adds a member value pair to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final JEnumConstant aValue)
  {
    return _addValue (sName, wrap (aValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final JEnumConstant... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}. This
   * can be used for e.g to specify
   *
   * <pre>
   * &#64;Anno(value=Integer.class);
   * </pre>
   *
   * For adding a value of Class&lt;? extends Annotation&gt; {@link #annotationParam(String, Class)}
   *
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final Class <?> aValue)
  {
    return param (SPECIAL_KEY_VALUE, aValue);
  }

  /**
   * Adds a member value pair to this annotation. This can be used for e.g to specify
   *
   * <pre>
   * &#64;XmlCollectionItem(type=Integer.class);
   * </pre>
   *
   * For adding a value of Class&lt;? extends Annotation&gt; {@link #annotationParam(String, Class)}
   *
   * @param sName
   *        The simple name for this annotation param
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final Class <?> aValue)
  {
    return _addValue (sName, wrap (aValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final Class <?>... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final AbstractJTypeUse aValue)
  {
    return param (SPECIAL_KEY_VALUE, aValue);
  }

  /**
   * Adds a member value pair to this annotation based on the type represented by the given
   * {@link AbstractJTypeUse}
   *
   * @param sName
   *        The simple name for this annotation param
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final AbstractJTypeUse aValue)
  {
    return _addValue (sName, wrap (aValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final AbstractJTypeUse... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair to this annotation using the name {@value #SPECIAL_KEY_VALUE}.
   *
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   * @since 3.2.0
   */
  @NonNull
  public JAnnotationUse param (@NonNull final IJExpression aValue)
  {
    return param (SPECIAL_KEY_VALUE, aValue);
  }

  /**
   * Adds a member value pair to this annotation.
   *
   * @param sName
   *        The simple name for this annotation
   * @param aValue
   *        The value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse param (@NonNull final String sName, @NonNull final IJExpression aValue)
  {
    return _addValue (sName, wrap (aValue));
  }

  @NonNull
  public JAnnotationUse paramArray (@NonNull final String sName, @NonNull final IJExpression... aValues)
  {
    paramArray (sName).params (aValues);
    return this;
  }

  /**
   * Adds a member value pair which is of type array to this annotation
   *
   * @param sName
   *        The simple name for this annotation
   * @return The {@link JAnnotationArrayMember}. For adding array aValues
   * @see JAnnotationArrayMember
   */
  @NonNull
  public JAnnotationArrayMember paramArray (@NonNull final String sName)
  {
    final JAnnotationArrayMember aArrayMember = new JAnnotationArrayMember (owner ());
    _addValue (sName, aArrayMember);
    return aArrayMember;
  }

  /**
   * Adds a member value pair to this annotation for adding class values as param
   *
   * @see #param(String, Class)
   * @param sName
   *        The simple name for this annotation
   * @param aValue
   *        The annotation class which is member value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse annotationParam (@NonNull final String sName,
                                         @NonNull final Class <? extends Annotation> aValue)
  {
    return annotationParam (sName, owner ().ref (aValue));
  }

  /**
   * Adds a member value pair to this annotation for adding class values as param
   *
   * @see #param(String, Class)
   * @param sName
   *        The simple name for this annotation
   * @param aValue
   *        The annotation class which is member value for this annotation
   * @return <code>this</code> for chaining
   */
  @NonNull
  public JAnnotationUse annotationParam (@NonNull final String sName, @NonNull final AbstractReferenceUse aValue)
  {
    final JAnnotationUse aAnnotationUse = new JAnnotationUse (aValue);
    _addValue (sName, aAnnotationUse);
    return aAnnotationUse;
  }

  @Nonnegative
  public int size ()
  {
    return m_aMemberValues.size ();
  }

  public boolean isDefaultOnly ()
  {
    return m_aMemberValues.size () == 1 && m_aMemberValues.containsKey (SPECIAL_KEY_VALUE);
  }

  public void generate (final IJFormatter f)
  {
    f.print ('@').generable (m_aAnnotationClass);
    if (!m_aMemberValues.isEmpty ())
    {
      f.print ('(');
      if (isDefaultOnly ())
      {
        // short form
        f.generable (m_aMemberValues.get (SPECIAL_KEY_VALUE));
      }
      else
      {
        // More than 1 or not just "default"
        boolean bFirst = true;
        for (final Map.Entry <String, AbstractJAnnotationValue> mapEntry : m_aMemberValues.entrySet ())
        {
          if (bFirst)
            bFirst = false;
          else
            f.print (',');
          f.print (mapEntry.getKey ()).print ('=').generable (mapEntry.getValue ());
        }
      }
      f.print (')');
    }
  }
}
