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

import java.nio.CharBuffer;
import java.util.function.Function;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.*;
import com.helger.jcodemodel.components.expressions.literals.JAtomDouble;
import com.helger.jcodemodel.components.expressions.literals.JAtomFloat;
import com.helger.jcodemodel.components.expressions.literals.JAtomInt;
import com.helger.jcodemodel.components.expressions.literals.JAtomLong;
import com.helger.jcodemodel.components.expressions.literals.JStringLiteral;
import com.helger.jcodemodel.components.expressions.literals.JTextBlock;
import com.helger.jcodemodel.components.expressionstatements.JAssignment;
import com.helger.jcodemodel.components.expressionstatements.JInvocation;
import com.helger.jcodemodel.components.expressionstatements.JSwitchExpression;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;
import com.helger.jcodemodel.components.types.used.JNarrowedUse;
import com.helger.jcodemodel.components.variables.JVar;

/**
 * Factory methods that generate various {@link IJExpression}s.
 */
public final class JExpr
{
  /**
   * Boolean constant that represents <code>true</code>
   */
  @NonNull
  public static final JAtom TRUE = new JAtom ("true");

  /**
   * Boolean constant that represents <code>false</code>
   */
  @NonNull
  public static final JAtom FALSE = new JAtom ("false");

  private static final String CHAR_ESCAPE = "\b\t\n\f\r\"\'\\";
  private static final String CHAR_MACRO = "btnfr\"'\\";
  private static final JAtom THIS = new JAtom ("this");
  private static final JAtom SUPER = new JAtom ("super");
  private static final JAtom NULL = new JAtom ("null");

  /**
   * This class is not instancable.
   */
  private JExpr ()
  {}

  @NonNull
  public static JAssignment assign (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs);
  }

  @NonNull
  public static JAssignment assignPlus (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "+");
  }

  @NonNull
  public static JAssignment assignMinus (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "-");
  }

  @NonNull
  public static JAssignment assignTimes (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "*");
  }

  @NonNull
  public static JAssignment assignDivide (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "/");
  }

  @NonNull
  public static JAssignment assignShl (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "<<");
  }

  @NonNull
  public static JAssignment assignShr (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, ">>");
  }

  @NonNull
  public static JAssignment assignShrz (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, ">>>");
  }

  @NonNull
  public static JAssignment assignBand (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "&");
  }

  @NonNull
  public static JAssignment assignXor (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "^");
  }

  @NonNull
  public static JAssignment assignBor (@NonNull final IJAssignmentTarget aLhs, @NonNull final IJExpression aRhs)
  {
    return new JAssignment (aLhs, aRhs, "|");
  }

  @NonNull
  public static JOpUnary incr (@NonNull final IJExpression aExpr)
  {
    return JOp.postincr (aExpr);
  }

  @NonNull
  public static JOpUnary preincr (@NonNull final IJExpression aExpr)
  {
    return JOp.preincr (aExpr);
  }

  @NonNull
  public static JOpUnary decr (@NonNull final IJExpression aExpr)
  {
    return JOp.postdecr (aExpr);
  }

  @NonNull
  public static JOpUnary predecr (@NonNull final IJExpression aExpr)
  {
    return JOp.predecr (aExpr);
  }

  @NonNull
  public static JInvocation _new (@NonNull final AbstractJTypeUse aType)
  {
    return new JInvocation (aType);
  }

  @NonNull
  public static JInvocation invoke (@NonNull final String sMethod)
  {
    return invoke ((IJExpression) null, sMethod);
  }

  @NonNull
  public static JInvocation invokeThis (@NonNull final String sMethod)
  {
    return invoke (JExpr._this (), sMethod);
  }

  @NonNull
  public static JInvocation invoke (@NonNull final JMethod aMethod)
  {
    return invoke ((IJExpression) null, aMethod);
  }

  @NonNull
  public static JInvocation invokeThis (@NonNull final JMethod aMethod)
  {
    return invoke (JExpr._this (), aMethod);
  }

  @NonNull
  public static JInvocation invoke (@Nullable final IJExpression aLhs, @NonNull final JMethod aMethod)
  {
    return new JInvocation (aMethod.owner (), aLhs, aMethod);
  }

  @NonNull
  public static JInvocation invoke (@Nullable final IJExpression aLhs, @NonNull final String sMethod)
  {
    // No owner available
    return new JInvocation ((JCodeModel) null, aLhs, sMethod);
  }

  @NonNull
  public static JInvocation invoke (@Nullable final JCodeModel aOwner,
                                    @Nullable final IJExpression aLhs,
                                    @NonNull final String sMethod)
  {
    return new JInvocation (aOwner, aLhs, sMethod);
  }

  @NonNull
  public static JInvocation invokeSuper ()
  {
    return JInvocation._super ();
  }

  @NonNull
  public static JFieldRef ref (@NonNull final JVar aField)
  {
    return ref (null, aField);
  }

  @NonNull
  public static JFieldRef ref (@NonNull final String sField)
  {
    return ref (null, sField);
  }

  @NonNull
  public static JFieldRef ref (@NonNull final JRecordComponent aRecordComponent)
  {
    return ref (null, aRecordComponent.name ());
  }

  @NonNull
  public static JFieldRef ref (@Nullable final IJExpression aLhs, @NonNull final JVar aField)
  {
    return new JFieldRef (aLhs, aField);
  }

  @NonNull
  public static JFieldRef ref (@Nullable final IJExpression aLhs, @NonNull final String sField)
  {
    return new JFieldRef (aLhs, sField);
  }

  /**
   * Create a fully qualified reference to an enum constant in the form <code>class.enumentry</code>
   *
   * @param aType
   *        Class/type to use. May not be <code>null</code>.
   * @param sName
   *        Name of the enum constant. May neither be <code>null</code> nor empty.
   * @return [type].[name]
   */
  @NonNull
  public static JEnumConstantRef enumConstantRef (@NonNull final AbstractReferenceUse aType, @NonNull final String sName)
  {
    return new JEnumConstantRef (aType, sName);
  }

  /**
   * @param aField
   *        field name to reference
   * @return [this].[field]
   */
  @NonNull
  public static JFieldRef refthis (@NonNull final JVar aField)
  {
    return new JFieldRef (null, aField, true);
  }

  /**
   * @param sField
   *        field name to reference
   * @return [this].[field]
   */
  @NonNull
  public static JFieldRef refthis (@NonNull final String sField)
  {
    return new JFieldRef (null, sField, true);
  }

  /**
   * @param aRecordComponent
   *        Record component name to reference
   * @return [this].[field]
   * @since 4.2.0
   */
  @NonNull
  public static JFieldRef refthis (@NonNull final JRecordComponent aRecordComponent)
  {
    return new JFieldRef (null, aRecordComponent.name (), true);
  }

  @NonNull
  public static JFieldRef refthis (@Nullable final IJExpression aLhs, @NonNull final JVar aField)
  {
    return new JFieldRef (aLhs, aField, true);
  }

  @NonNull
  public static JFieldRef refthis (@Nullable final IJExpression aLhs, @NonNull final String sField)
  {
    return new JFieldRef (aLhs, sField, true);
  }

  /**
   * Add ".class"
   *
   * @param aClass
   *        The class to use ".class" of
   * @return The ".class" expression
   */
  @NonNull
  public static IJExpression dotClass (@NonNull final AbstractJTypeUse aClass)
  {
    return (@NonNull final IJFormatter f) -> {
      final AbstractJTypeUse c = aClass instanceof final JNarrowedUse j ? j.basis () : aClass;
      f.generable (c).print (".class");
    };
  }

  @NonNull
  public static JArrayCompRef component (@NonNull final IJExpression aLhs, @NonNull final IJExpression aIndex)
  {
    return new JArrayCompRef (aLhs, aIndex);
  }

  @NonNull
  public static JCast cast (@NonNull final AbstractJTypeUse aType, @NonNull final IJExpression aExpr)
  {
    return new JCast (aType, aExpr);
  }

  @NonNull
  public static JArray newArray (@NonNull final AbstractJTypeUse aType)
  {
    return newArray (aType, null);
  }

  /**
   * Generates {@code new T[size]}.
   *
   * @param aType
   *        The aType of the array component. 'T' or {@code new T[size]}.
   * @param aSize
   *        Size of the array
   * @return New {@link JArray}
   */
  @NonNull
  public static JArray newArray (@NonNull final AbstractJTypeUse aType, @Nullable final IJExpression aSize)
  {
    // you cannot create an array whose component aType is a generic
    return new JArray (aType.erasure (), aSize);
  }

  /**
   * Generates {@code new T[size]}.
   *
   * @param aType
   *        The aType of the array component. 'T' or {@code new T[size]}.
   * @param nSize
   *        Size of the array
   * @return New {@link JArray}
   */
  @NonNull
  public static JArray newArray (@NonNull final AbstractJTypeUse aType, @Nonnegative final int nSize)
  {
    return newArray (aType, lit (nSize));
  }

  /**
   * Generates static array init for variables
   *
   * @param initializers
   *        The existing variable initializers to use.
   * @return a new array static init
   */
  public static JArrayInit arrayInit (@Nullable final IVariableInitializer... initializers)
  {
    return new JArrayInit (initializers);
  }

  static <T> JArrayInit arrayInit (@NonNull final Stream <T> stream, final Function <T, IVariableInitializer> converter)
  {
    return new JArrayInit (stream.map (converter).toArray (IVariableInitializer []::new));
  }

  public static JArrayInit arrayInit (final int start, final int... rest)
  {
    return arrayInit (IntStream.concat (IntStream.of (start), rest == null ? IntStream.empty () : IntStream.of (rest))
                               .boxed (), JExpr::lit);
  }

  public static JArrayInit arrayInit (final char start, final char... rest)
  {
    return arrayInit (IntStream.concat (IntStream.of (start),
                                        rest == null ? IntStream.empty () : CharBuffer.wrap (rest).chars ()).boxed (),
                      i -> lit ((char) i.intValue ()));
  }

  public static JArrayInit arrayInit (final double start, final double... rest)
  {
    return arrayInit (DoubleStream.concat (DoubleStream.of (start),
                                           rest == null ? DoubleStream.empty () : DoubleStream.of (rest)).boxed (),
                      (Function <Double, IVariableInitializer>) JExpr::lit);
  }

  /**
   * @return a reference to "this", an implicit reference to the current object.
   */
  @NonNull
  public static JAtom _this ()
  {
    return THIS;
  }

  /**
   * @return a reference to "super", an implicit reference to the super class.
   * @see #invokeSuper() for the invocation
   */
  @NonNull
  public static JAtom _super ()
  {
    return SUPER;
  }

  /* -- Literals -- */

  @NonNull
  public static JAtom _null ()
  {
    return NULL;
  }

  @NonNull
  public static JAtom lit (final boolean b)
  {
    return b ? TRUE : FALSE;
  }

  @NonNull
  public static JAtomInt lit (final int n)
  {
    return new JAtomInt (n);
  }

  @NonNull
  public static JAtomLong lit (final long n)
  {
    return new JAtomLong (n);
  }

  @NonNull
  public static JAtomFloat lit (final float f)
  {
    return new JAtomFloat (f);
  }

  @NonNull
  public static JAtomDouble lit (final double d)
  {
    return new JAtomDouble (d);
  }

  /**
   * Escapes the given string, then surrounds it by the specified quotation mark.
   *
   * @param cQuote
   *        Quote char. Either single quote (') or double quote (")
   * @param sStr
   *        Source string to quote
   * @return Qutoed string
   */
  @NonNull
  public static String quotify (final char cQuote, @NonNull final String sStr)
  {
    final int n = sStr.length ();
    final StringBuilder sb = new StringBuilder (n + 2);
    sb.append (cQuote);
    for (final char c : sStr.toCharArray ())
    {
      final int j = CHAR_ESCAPE.indexOf (c);
      if (j >= 0)
      {
        if ((cQuote == '"' && c == '\'') || (cQuote == '\'' && c == '"'))
        {
          sb.append (c);
        }
        else
        {
          sb.append ('\\');
          sb.append (CHAR_MACRO.charAt (j));
        }
      }
      else // technically Unicode escape shouldn't be done here,
        // for it's a lexical level handling.
        //
        // However, various tools are so broken around this area,
        // so just to be on the safe side, it's better to do
        // the escaping here (regardless of the actual file encoding)
        //
        // see bug
        if (c < 0x20 || c > 0x7E)
        {
          // not printable. use Unicode escape
          sb.append ("\\u");
          final String hex = Integer.toHexString (c & 0xFFFF);
          for (int k = hex.length (); k < 4; k++)
          {
            sb.append ('0');
          }
          sb.append (hex);
        }
        else
        {
          sb.append (c);
        }
    }
    sb.append (cQuote);
    return sb.toString ();
  }

  @NonNull
  public static JAtom lit (final char c)
  {
    return new JAtom (quotify ('\'', Character.toString (c)));
  }

  @NonNull
  public static JStringLiteral lit (@NonNull final String sStr)
  {
    return new JStringLiteral (sStr);
  }

  @NonNull
  public static JTextBlock textBlock (@NonNull final String... lines)
  {
    final JTextBlock ret = new JTextBlock ();
    if ((lines != null) && (lines.length != 0))
    {
      Stream.of (lines).forEach (ret::add);
    }
    return ret;
  }

  /**
   * Creates an aExpr directly from a source code fragment.
   * <p>
   * This method can be used as a short-cut to create a JExpression. For example, instead of
   * <code>_a.gt(_b)</code>, you can write it as: <code>JExpr.direct("a&gt;b")</code>.
   * <p>
   * Be warned that there is a danger in using this method, as it obfuscates the object model.
   *
   * @param sSourceCode
   *        Java source code
   * @return Direct aExpr
   */
  @NonNull
  public static IJExpression direct (@NonNull final String sSourceCode)
  {
    return f -> f.print ('(').print (sSourceCode).print (')');
  }

  /**
   * Just a sanity wrapper around {@link JOp#cond(IJExpression, IJExpression, IJExpression)} for
   * easier finding.
   *
   * @param aCond
   *        Condition
   * @param aIfTrue
   *        True condition
   * @param aIfFalse
   *        False condition
   * @return The created aExpr
   */
  @NonNull
  public static JOpTernary cond (@NonNull final IJExpression aCond,
                                 @NonNull final IJExpression aIfTrue,
                                 @NonNull final IJExpression aIfFalse)
  {
    return JOp.cond (aCond, aIfTrue, aIfFalse);
  }

  @NonNull
  public static JInstanceOfVar instanceOf (@NonNull final IJExpression expr,
                                           @NonNull final AbstractJTypeUse type,
                                           @NonNull final String name)
  {
    return new JInstanceOfVar (expr, type, name);
  }

  @NonNull
  public static JSwitchExpression _switch (@NonNull final IJExpression exp)
  {
    return new JSwitchExpression (exp);
  }
}
