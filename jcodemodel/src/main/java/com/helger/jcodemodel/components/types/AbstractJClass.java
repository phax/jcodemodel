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
package com.helger.jcodemodel.components.types;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.AbstractJType;
import com.helger.jcodemodel.components.EWildcardBoundMode;
import com.helger.jcodemodel.components.IJAnnotatable;
import com.helger.jcodemodel.components.IJExpression;
import com.helger.jcodemodel.components.JAnnotationUse;
import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.expressions.JFieldRef;
import com.helger.jcodemodel.components.expressions.JLambdaMethodRef;
import com.helger.jcodemodel.components.expressionstatements.JInvocation;
import com.helger.jcodemodel.components.variables.JVar;

/**
 * Represents a Java reference type, such as a class, an interface, an enum, an array type, a
 * parameterized type.
 * <p>
 * To be exact, this object represents an "use" of a reference type, not necessarily a declaration
 * of it, which is modeled as {@link JDefinedClass}.
 */
public abstract class AbstractJClass extends AbstractJType
{
  /**
   * Sometimes useful reusable empty array.
   */
  public static final JTypeVar [] EMPTY_ARRAY = {};

  private final JCodeModel m_aOwner;
  private JArrayClass m_aArrayClass;

  protected AbstractJClass (@NonNull final JCodeModel aOwner)
  {
    m_aOwner = ValueEnforcer.notNull (aOwner, "Owner");
  }

  @NonNull
  public final JCodeModel owner ()
  {
    return m_aOwner;
  }

  /**
   * Gets the name of this class.
   *
   * @return name of this class, without any qualification. For example, this method returns
   *         "String" for <code>java.lang.String</code>.
   */
  @Override
  public abstract String name ();

  /**
   * Gets the package to which this class belongs. TODO: shall we move move this down?
   *
   * @return The {@link JPackage} this class belongs to. Is usually not <code>null</code> except for
   *         the {@link JTypeVar} and the {@link JTypeWildcard} implementation.
   */
  public abstract JPackage _package ();

  /**
   * @return the class in which this class is nested, or <code>null</code> if this is a top-level
   *         class.
   */
  @Nullable
  public AbstractJClass outer ()
  {
    return null;
  }

  /**
   * Gets the super class of this class.
   *
   * @return Returns the {@link AbstractJClass} representing the superclass of the entity (class or
   *         interface) represented by this {@link AbstractJClass}. Even if no super class is given
   *         explicitly or this {@link AbstractJClass} is not a class, this method still returns
   *         {@link AbstractJClass} for {@link Object}. If this {@link AbstractJClass} represents
   *         {@link Object}, return null.
   */
  @Nullable
  public abstract AbstractJClass _extends ();

  /**
   * Iterates all super interfaces directly implemented by this class/interface.
   *
   * @return A non-null valid iterator that iterates all {@link AbstractJClass} objects that
   *         represents those interfaces implemented by this object.
   */
  @NonNull
  public abstract Iterator <AbstractJClass> _implements ();

  /**
   * @return <code>true</code> if this object represents an interface.
   */
  public abstract boolean isInterface ();

  /**
   * @return <code>true</code> if this class is an abstract class.
   */
  public abstract boolean isAbstract ();

  /**
   * @return If this class represents one of the wrapper classes defined in the
   *         <code>java.lang</code> package, return the corresponding primitive type. Otherwise
   *         <code>null</code>.
   */
  @Nullable
  public JPrimitiveType getPrimitiveType ()
  {
    return null;
  }

  /**
   * @deprecated calling this method from {@link AbstractJClass} would be meaningless, since it's
   *             always guaranteed to return <code>this</code>.
   */
  @Deprecated
  @Override
  public final AbstractJClass boxify ()
  {
    return this;
  }

  @Override
  @NonNull
  public final AbstractJType unboxify ()
  {
    final JPrimitiveType aPrimitiveType = getPrimitiveType ();
    return aPrimitiveType == null ? this : aPrimitiveType;
  }

  @Override
  @NonNull
  public AbstractJClass erasure ()
  {
    return this;
  }

  /**
   * Gets the parameterization of the given base type.
   * <p>
   * For example, given the following
   *
   * <pre>
   * <code>
   * interface Foo&lt;T&gt; extends List&lt;List&lt;T&gt;&gt; {}
   * interface Bar extends Foo&lt;String&gt; {}
   * </code>
   * </pre>
   *
   * This method works like this:
   *
   * <pre>
   * <code>
   * getBaseClass( Bar, List ) = List&lt;List&lt;String&gt;
   * getBaseClass( Bar, Foo  ) = Foo&lt;String&gt;
   * getBaseClass( Foo&lt;? extends Number&gt;, Collection ) = Collection&lt;List&lt;? extends Number&gt;&gt;
   * getBaseClass( ArrayList&lt;? extends BigInteger&gt;, List ) = List&lt;? extends BigInteger&gt;
   * </code>
   * </pre>
   *
   * @param aBaseType
   *        The class whose parameterization we are interested in.
   * @return The use of {@code baseType} in {@code this} type. or null if the type is not assignable
   *         to the base type.
   */
  @Nullable
  public final AbstractJClass getBaseClass (@NonNull final AbstractJClass aBaseType)
  {
    if (erasure ().equals (aBaseType))
      return this;

    final AbstractJClass b = _extends ();
    if (b != null)
    {
      final AbstractJClass bc = b.getBaseClass (aBaseType);
      if (bc != null)
        return bc;
    }

    final Iterator <AbstractJClass> itfs = _implements ();
    while (itfs.hasNext ())
    {
      final AbstractJClass bc = itfs.next ().getBaseClass (aBaseType);
      if (bc != null)
        return bc;
    }

    return null;
  }

  @Nullable
  public final AbstractJClass getBaseClass (@NonNull final Class <?> aBaseType)
  {
    return getBaseClass (owner ().ref (aBaseType));
  }

  @Override
  @NonNull
  public JArrayClass array ()
  {
    if (m_aArrayClass == null)
      m_aArrayClass = new JArrayClass (owner (), this);
    return m_aArrayClass;
  }

  /**
   * "Narrows" a generic class to a concrete class by specifying a type argument.<br>
   * <code>.narrow(X)</code> builds <code>Set&lt;X&gt;</code> from <code>Set</code>.
   *
   * @param aClazz
   *        class to narrow with
   * @return Never <code>null</code>. Narrowed class.
   */
  @NonNull
  public JNarrowedClass narrow (@NonNull final Class <?> aClazz)
  {
    return narrow (owner ().ref (aClazz));
  }

  @NonNull
  public AbstractJClass narrow (@NonNull final Class <?>... aClazzes)
  {
    final List <AbstractJClass> r = new ArrayList <> (aClazzes.length);
    for (final Class <?> aElement : aClazzes)
      r.add (owner ().ref (aElement));
    return narrow (r);
  }

  /**
   * "Narrows" a generic class to a concrete class by specifying a type argument. <br>
   * <code>.narrow(X)</code> builds <code>Set&lt;X&gt;</code> from <code>Set</code>.
   *
   * @param aClazz
   *        class to narrow with
   * @return Never <code>null</code>. Narrowed class.
   */
  @NonNull
  public JNarrowedClass narrow (@NonNull final AbstractJClass aClazz)
  {
    return new JNarrowedClass (this, aClazz);
  }

  @NonNull
  public JNarrowedClass narrow (@NonNull final AbstractJType aType)
  {
    return narrow (aType.boxify ());
  }

  @NonNull
  public AbstractJClass narrow (@NonNull final AbstractJClass... aClazz)
  {
    return new JNarrowedClass (this, Arrays.asList (aClazz.clone ()));
  }

  @NonNull
  public AbstractJClass narrow (@NonNull final List <? extends AbstractJClass> aClazz)
  {
    return new JNarrowedClass (this, new ArrayList <> (aClazz));
  }

  /**
   * @return A narrowed type without any type parameter (as in <code>HashMap &lt;&gt;</code>)
   */
  @NonNull
  public AbstractJClass narrowEmpty ()
  {
    return new JNarrowedClass (this, new ArrayList <> ());
  }

  /**
   * @return A narrowed type just with a "?" parameter (as in <code>HashMap &lt;?&gt;</code>)
   * @since 3.0.0
   */
  @NonNull
  public AbstractJClass narrowAny ()
  {
    return narrow (owner ().wildcard ());
  }

  /**
   * Creates a new type with a type-use annotation (JSR 308, Java 8+).
   * <p>
   * This is different from {@link IJAnnotatable#annotate(Class)} which adds annotations to
   * <em>declarations</em> (classes, methods, fields). This method creates a new <em>type</em> that
   * includes the annotation, for use in contexts like generic type arguments.
   * <p>
   * <b>Comparison:</b>
   * 
   * <pre>
   * // Declaration annotation using annotate() - annotates the field itself:
   * // Generates: @NotNull private List&lt;String&gt; items;
   * field.annotate (NotNull.class);
   *
   * // Type-use annotation using annotated() - annotates the type argument:
   * // Generates: private List&lt;@NotNull String&gt; items;
   * cm.ref (List.class).narrow (cm.ref (String.class).annotated (NotNull.class));
   * </pre>
   * <p>
   * <b>Example usage:</b>
   * 
   * <pre>
   * AbstractJClass itemClass = codeModel.ref (Item.class);
   * AbstractJClass annotatedItem = itemClass.annotated (Valid.class);
   * AbstractJClass listType = codeModel.ref (List.class).narrow (annotatedItem);
   * // Generates: List&lt;@Valid Item&gt;
   * </pre>
   *
   * @param aClazz
   *        The annotation class to apply as a type-use annotation.
   * @return A new {@link JAnnotatedClass} wrapping this class with the annotation.
   * @since 4.2.0
   * @see IJAnnotatable#annotate(Class) for adding annotations to declarations
   */
  @NonNull
  public JAnnotatedClass annotated (@NonNull final Class <? extends Annotation> aClazz)
  {
    ValueEnforcer.notNull (aClazz, "Clazz");
    return annotated (owner ().ref (aClazz));
  }

  /**
   * Creates a new type with a type-use annotation (JSR 308, Java 8+).
   * <p>
   * This is different from {@link IJAnnotatable#annotate(AbstractJClass)} which adds annotations to
   * <em>declarations</em> (classes, methods, fields). This method creates a new <em>type</em> that
   * includes the annotation, for use in contexts like generic type arguments.
   * <p>
   * <b>Comparison:</b>
   * 
   * <pre>
   * // Declaration annotation using annotate() - annotates the field itself:
   * // Generates: @NotNull private List&lt;String&gt; items;
   * field.annotate (NotNull.class);
   *
   * // Type-use annotation using annotated() - annotates the type argument:
   * // Generates: private List&lt;@NotNull String&gt; items;
   * cm.ref (List.class).narrow (cm.ref (String.class).annotated (NotNull.class));
   * </pre>
   * <p>
   * <b>Example usage:</b>
   * 
   * <pre>
   * AbstractJClass itemClass = codeModel.ref (Item.class);
   * AbstractJClass validAnnotation = codeModel.ref (Valid.class);
   * AbstractJClass annotatedItem = itemClass.annotated (validAnnotation);
   * AbstractJClass listType = codeModel.ref (List.class).narrow (annotatedItem);
   * // Generates: List&lt;@Valid Item&gt;
   * </pre>
   *
   * @param aClazz
   *        The annotation class to apply as a type-use annotation.
   * @return A new {@link JAnnotatedClass} wrapping this class with the annotation.
   * @since 4.2.0
   * @see IJAnnotatable#annotate(AbstractJClass) for adding annotations to declarations
   */
  @NonNull
  public JAnnotatedClass annotated (@NonNull final AbstractJClass aClazz)
  {
    ValueEnforcer.notNull (aClazz, "Clazz");
    return new JAnnotatedClass (this, new JAnnotationUse (aClazz));
  }

  /**
   * Creates a new type with a type-use annotation (JSR 308, Java 8+).
   * <p>
   * This overload accepts a pre-configured {@link JAnnotationUse}, allowing annotations with
   * parameters:
   * 
   * <pre>
   * JAnnotationUse sizeAnnotation = new JAnnotationUse (codeModel.ref (Size.class));
   * sizeAnnotation.param ("min", 1).param ("max", 10);
   * AbstractJClass annotatedString = stringClass.annotated (sizeAnnotation);
   * // Generates: @Size(min = 1, max = 10) String
   * </pre>
   *
   * @param aAnnotation
   *        The pre-configured annotation to apply as a type-use annotation.
   * @return A new {@link JAnnotatedClass} wrapping this class with the annotation.
   * @since 4.2.0
   * @see #annotated(Class) for simple annotations without parameters
   */
  @NonNull
  public JAnnotatedClass annotated (@NonNull final JAnnotationUse aAnnotation)
  {
    ValueEnforcer.notNull (aAnnotation, "Annotation");
    return new JAnnotatedClass (this, aAnnotation);
  }

  /**
   * @return If this class is parameterized, the type parameters of the given index.
   */
  @NonNull
  public List <? extends AbstractJClass> getTypeParameters ()
  {
    return Collections.emptyList ();
  }

  /**
   * Iterates all the type parameters of this class/interface. <br>
   * For example, if this {@link AbstractJClass} represents <code>Set&lt;T&gt;</code>, this method
   * returns an array that contains single {@link JTypeVar} for 'T'.
   *
   * @return All type parameters as array.
   */
  @NonNull
  public JTypeVar [] typeParams ()
  {
    return EMPTY_ARRAY;
  }

  /**
   * @return <code>true</code> if this class is a parameterized class.
   */
  public final boolean isParameterized ()
  {
    return erasure () != this;
  }

  /**
   * Create "? extends T" from T.
   *
   * @return never <code>null</code>
   * @deprecated Use {@link #wildcardExtends()} instead
   */
  @NonNull
  @Deprecated
  public final JTypeWildcard wildcard ()
  {
    return wildcardExtends ();
  }

  /**
   * Create "? extends T" from T.
   *
   * @return never <code>null</code>
   * @since 3.0.0
   */
  @NonNull
  public final JTypeWildcard wildcardExtends ()
  {
    return wildcard (EWildcardBoundMode.EXTENDS);
  }

  /**
   * Create "? super T" from T.
   *
   * @return never <code>null</code>
   */
  @NonNull
  public final JTypeWildcard wildcardSuper ()
  {
    return wildcard (EWildcardBoundMode.SUPER);
  }

  /**
   * Create "? extends T" from T or "? super T" from T.
   *
   * @param eMode
   *        "extends" or "super"
   * @return never <code>null</code>
   */
  @NonNull
  public final JTypeWildcard wildcard (@NonNull final EWildcardBoundMode eMode)
  {
    return new JTypeWildcard (this, eMode);
  }

  /**
   * Substitutes the type variables with their actual arguments. <br>
   * For example, when this class is Map&lt;String,Map&lt;V&gt;&gt;, (where V then doing
   * substituteParams( V, Integer ) returns a {@link AbstractJClass} for
   * <code>Map&lt;String,Map&lt;Integer&gt;&gt;</code>. <br>
   * This method needs to work recursively.
   *
   * @param aVariables
   *        Type variables
   * @param aBindings
   *        Bindings
   * @return Never <code>null</code>.
   */
  @NonNull
  protected abstract AbstractJClass substituteParams (@NonNull JTypeVar [] aVariables,
                                                      @NonNull List <? extends AbstractJClass> aBindings);

  /**
   * Get all inner classes of this class.
   *
   * @return Never <code>null</code>.
   * @since 3.0.3
   */
  @NonNull
  public Collection <AbstractJClassContainer <?>> getAllInnerClasses ()
  {
    if (this instanceof AbstractJClassContainer <?>)
    {
      @SuppressWarnings ("rawtypes")
      final Collection <AbstractJClassContainer <?>> aInnerClasses = ((AbstractJClassContainer) this).classes ();
      return aInnerClasses;
    }
    return Collections.emptyList ();
  }

  /**
   * Check if this class is a class container and if so try to find the inner class with the
   * provided name.
   *
   * @param sName
   *        The name to check. May be <code>null</code>.
   * @return The inner class with the provided name.
   * @since 3.0.3
   */
  @Nullable
  public AbstractJClassContainer <?> getInnerClass (@Nullable final String sName)
  {
    for (final AbstractJClassContainer <?> aInnerClass : getAllInnerClasses ())
      if (aInnerClass.name ().equals (sName))
        return aInnerClass;
    return null;
  }

  /**
   * @return name<code>.class</code>
   */
  @NonNull
  public final IJExpression dotclass ()
  {
    return JExpr.dotClass (this);
  }

  /**
   * Generates a static method invocation.
   *
   * @param aMethod
   *        Method to be invoked
   * @return Newly created {@link JInvocation}
   */
  @NonNull
  public final JInvocation staticInvoke (@NonNull final JMethod aMethod)
  {
    return new JInvocation (owner (), this, aMethod);
  }

  /**
   * Generates a static method invocation.
   *
   * @param sMethod
   *        Method to be invoked
   * @return Newly created {@link JInvocation}
   */
  @NonNull
  public final JInvocation staticInvoke (@NonNull final String sMethod)
  {
    return new JInvocation (owner (), this, sMethod);
  }

  /**
   * Static field reference.
   *
   * @param sField
   *        Field to be referenced
   * @return Newly created {@link JFieldRef}
   */
  @NonNull
  public final JFieldRef staticRef (@NonNull final String sField)
  {
    return new JFieldRef (this, sField);
  }

  /**
   * Static field reference.
   *
   * @param aField
   *        Field to be referenced
   * @return Newly created {@link JFieldRef}
   */
  @NonNull
  public final JFieldRef staticRef (@NonNull final JVar aField)
  {
    return new JFieldRef (this, aField);
  }

  /**
   * Method reference for JDK8 (as in <code>String::valueOf</code>) for the special
   * <code>::new</code>.
   *
   * @return Newly created {@link JLambdaMethodRef}
   * @since 3.2.4
   */
  @NonNull
  public final JLambdaMethodRef methodRefNew ()
  {
    return JLambdaMethodRef.createForNew (this);
  }

  /**
   * Method reference for JDK8 (as in <code>String::valueOf</code>).
   *
   * @param sMethod
   *        Method to be referenced
   * @return Newly created {@link JLambdaMethodRef}
   */
  @NonNull
  public final JLambdaMethodRef methodRef (@NonNull final String sMethod)
  {
    return new JLambdaMethodRef (this, sMethod);
  }

  /**
   * @param sName
   *        Enumeration constant name. May neither be <code>null</code> nor empty.
   * @return <code>class.name</code>
   * @since 3.2.4
   */
  @NonNull
  public final IJExpression enumConstantRef (@NonNull final String sName)
  {
    return JExpr.enumConstantRef (this, sName);
  }

  /**
   * @param aEnumEntry
   *        Enumeration item. May not be <code>null</code>.
   * @return <code>class.name</code>
   * @since 3.2.4
   */
  @NonNull
  public final IJExpression enumConstantRef (@NonNull final Enum <?> aEnumEntry)
  {
    return enumConstantRef (aEnumEntry.name ());
  }

  public void generate (@NonNull final IJFormatter f)
  {
    f.type (this);
  }

  /**
   * Prints the class name in javadoc @link format.
   *
   * @param f
   *        Formatter to be used
   */
  public void printLink (@NonNull final IJFormatter f)
  {
    f.print ("{@link ").generable (this).print ('}');
  }

  @Override
  public String toString ()
  {
    return getClass ().getName () + '(' + fullName () + ')';
  }
}
