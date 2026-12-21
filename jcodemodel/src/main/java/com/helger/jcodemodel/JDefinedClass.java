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
package com.helger.jcodemodel;

import java.lang.annotation.Annotation;
import java.util.*;
import java.util.stream.Stream;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.style.ReturnsImmutableObject;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.constructors.JConstructor;
import com.helger.jcodemodel.constructors.JEnumConstructor;
import com.helger.jcodemodel.constructors.JRecordConstructor;
import com.helger.jcodemodel.modifiers.EMod;
import com.helger.jcodemodel.patterns.JLazy;
import com.helger.jcodemodel.util.ClassNameComparator;
import com.helger.jcodemodel.vars.JFieldVar;
import com.helger.jcodemodel.writer.JFormatter;

/**
 * A generated Java class/interface/enum/....
 * <p>
 * This class models a declaration, and since a declaration can be always used as a reference, it
 * inherits {@link AbstractJClass}.
 * <h2>Where to go from here?</h2>
 * <p>
 * You'd want to generate fields and methods on a class. See
 * {@link #method(int, AbstractJType, String)} and {@link #field(int, AbstractJType, String)}.
 */
public class JDefinedClass extends AbstractJClassContainer <JDefinedClass> implements
                           IJGenerifiable,
                           IJAnnotatable,
                           IJDocCommentable
{
  /**
   * The optional header that is emitted prior to the package (Issue #47)
   */
  private JDocComment m_aHeaderComment;

  /**
   * Modifiers for the class declaration
   */
  private JMods m_aMods;

  /**
   * Name of the super class of this class.
   */
  private AbstractJClass m_aSuperClass;

  /**
   * List of interfaces that this class implements
   */
  private final Set <AbstractJClass> m_aInterfaces = new TreeSet <> (ClassNameComparator.getInstance ());

  /**
   * Set of the classes/interfaces permitted to inherit
   */
  private final LinkedHashSet <AbstractJClass> m_aPermited = new LinkedHashSet <> ();

  /**
   * Fields keyed by their names.
   */
  private final LinkedHashMap <String, com.helger.jcodemodel.JFieldVar> m_aFields = new LinkedHashMap <> ();

  /**
   * Static initializer, if this class has one
   */
  private JBlock m_aStaticInit;

  /**
   * Instance initializer, if this class has one
   */
  private JBlock m_aInstanceInit;

  /**
   * class javadoc
   */
  private JDocComment m_aJDoc;

  /**
   * Set of constructors for this class, if any
   */
  private final List <JConstructor> m_aConstructors = new ArrayList <> ();

  /**
   * Set of methods that are members of this class
   */
  private final List <JMethod> m_aMethods = new ArrayList <> ();

  /**
   * set of the extra declarations. Those are kept in the order of addition, removing duplicates,
   * and are added at the end of the body declaration.
   */
  private final LinkedHashSet <IJDeclaration> m_sExtraDeclarations = new LinkedHashSet <> ();

  /**
   * Flag that controls whether this class should be really generated or not. Sometimes it is useful
   * to generate code that refers to class X, without actually generating the code of X. This flag
   * is used to suppress X.java file in the output.
   */
  private boolean m_bHideFile = false;

  /**
   * String that will be put directly inside the generated code. Can be null.
   */
  private String m_sDirectBlock;

  /**
   * Set of enum constants that are keyed by names. In Java, enum constant order is actually
   * significant, because of order ID they get. So let's preserve the order.
   */
  private final Map <String, JEnumConstant> m_aEnumConstantsByName = new LinkedHashMap <> ();

  /**
   * Record components for record types. Order is significant.
   */
  private final List <JRecordComponent> m_aRecordComponents = new ArrayList <> ();

  /**
   * Compact constructor for record types, if defined.
   */
  private JMethod m_aCompactConstructor;

  /**
   * Annotations on this variable. Lazily created.
   */
  private List <JAnnotationUse> m_aAnnotations;

  /**
   * Helper class to implement {@link IJGenerifiable}.
   */
  private final IJGenerifiable m_aGenerifiable = new AbstractJGenerifiableImpl ()
  {
    @Override
    @NonNull
    public JCodeModel owner ()
    {
      // The owner is same as the owner of this defined class's owner
      return JDefinedClass.this.owner ();
    }
  };

  protected JDefinedClass (@NonNull final IJClassContainer <?> aParent,
                           final int nMods,
                           @Nullable final String sName,
                           @NonNull final EClassType eClassType)
  {
    this (aParent.owner (), aParent, nMods, eClassType, sName);
  }

  /**
   * Constructor for creating anonymous inner class.
   *
   * @param aOwner
   *        Owning code model
   * @param nMods
   *        Java modifier
   * @param sName
   *        Name of this class
   */
  protected JDefinedClass (@NonNull final JCodeModel aOwner, final int nMods, @Nullable final String sName)
  {
    this (aOwner, null, nMods, EClassType.CLASS, sName);
  }

  /**
   * JClass constructor
   *
   * @param aOwner
   *        Owning code model
   * @param aOuter
   *        Outer class or package
   * @param nMods
   *        Modifiers for this class declaration
   * @param eClassType
   *        Class type to use
   * @param sName
   *        Name of this class
   */
  private JDefinedClass (@NonNull final JCodeModel aOwner,
                         @Nullable final IJClassContainer <?> aOuter,
                         final int nMods,
                         @NonNull final EClassType eClassType,
                         @Nullable final String sName)
  {
    super (aOwner, aOuter, eClassType, sName);

    if (sName != null)
    {
      ValueEnforcer.notEmpty (sName, "Name");

      if (!JJavaName.isTypeIdentifier (sName))
        throw new IllegalArgumentException ("JDefinedClass name " + sName + " is invalid type name");
    }

    if (isInterface ())
    {
      m_aMods = JMods.forInterface (nMods);
    }
    else
    {
      m_aMods = JMods.forClass (nMods);
    }
  }

  /**
   * @return the current modifiers of this class. Always return non-null valid object.
   */
  @NonNull
  public JMods mods ()
  {
    return m_aMods;
  }

  /**
   * @return <code>true</code> if this is a record type, <code>false</code> otherwise.
   * @since 4.2.0
   */
  public boolean isRecord ()
  {
    return getClassType () == EClassType.RECORD;
  }

  /**
   * This class extends the specified class.
   *
   * @param aSuperClass
   *        Superclass for this class
   * @return This class
   */
  @NonNull
  public JDefinedClass _extends (@NonNull final AbstractJClass aSuperClass)
  {
    ValueEnforcer.notNull (aSuperClass, "SuperClass");
    if (isInterface ())
    {
      if (aSuperClass.isInterface ())
        return _implements (aSuperClass);
      throw new IllegalArgumentException ("unable to set the super class for an interface");
    }

    for (AbstractJClass o = aSuperClass.outer (); o != null; o = o.outer ())
    {
      if (this == o)
        throw new IllegalArgumentException ("Illegal class inheritance loop." +
                                            "  Outer class " +
                                            name () +
                                            " may not subclass from inner class: " +
                                            o.name ());
    }

    m_aSuperClass = aSuperClass;
    return this;
  }

  @NonNull
  public JDefinedClass _extends (@NonNull final Class <?> aSuperClass)
  {
    return _extends (owner ().ref (aSuperClass));
  }

  /**
   * Returns the class extended by this class.
   */
  @Override
  @NonNull
  public AbstractJClass _extends ()
  {
    if (m_aSuperClass == null)
    {
      m_aSuperClass = owner ().ref (Object.class);
    }
    return m_aSuperClass;
  }

  /**
   * This class implements the specifed interface.
   *
   * @param aInterface
   *        Interface that this class implements
   * @return This class
   */
  @NonNull
  public JDefinedClass _implements (@NonNull final AbstractJClass aInterface)
  {
    m_aInterfaces.add (aInterface);
    return this;
  }

  @NonNull
  public JDefinedClass _implements (@NonNull final Class <?> aInterface)
  {
    return _implements (owner ().ref (aInterface));
  }

  /**
   * Returns an iterator that walks the nested classes defined in this class.
   */
  @Override
  @NonNull
  public Iterator <AbstractJClass> _implements ()
  {
    return m_aInterfaces.iterator ();
  }

  /**
   * This class permits the specified class.
   *
   * @param aClasses
   *        classes that this class permits
   * @return This class
   */
  @NonNull
  public JDefinedClass permits (@NonNull final AbstractJClass @NonNull... aClasses)
  {
    if (aClasses != null)
    {
      for (final AbstractJClass ajc : aClasses)
      {
        if (ajc instanceof final JDefinedClass jdc)
        {
          m_aPermited.add (jdc);
        }
        else
          if (ajc instanceof final JReferencedClass jrc)
          {
            m_aPermited.add (jrc);
          }
          else
            throw new UnsupportedOperationException ("only " +
                                                     JDefinedClass.class.getSimpleName () +
                                                     " and " +
                                                     JReferencedClass.class.getSimpleName () +
                                                     " can be permitted");
      }
    }
    return this;
  }

  /**
   * If the named enum already exists, the reference to it is returned. Otherwise this method
   * generates a new enum reference with the given name and returns it.
   *
   * @param sName
   *        The name of the constant.
   * @return The generated type-safe enum constant.
   */
  @NonNull
  public JEnumConstant enumConstant (@NonNull final String sName)
  {
    return m_aEnumConstantsByName.computeIfAbsent (sName, k -> new JEnumConstant (this, k));
  }

  /**
   * Check if a specific enum constant name is already in use
   *
   * @param sName
   *        Enum constant name to check. May not be <code>null</code>.
   * @return <code>true</code> if it is contained, <code>false</code> otherwise
   */
  public boolean containsEnumConstant (@NonNull final String sName)
  {
    return m_aEnumConstantsByName.containsKey (sName);
  }

  /**
   * Adds a component to this record.
   *
   * @param aType
   *        Type of the component. May not be <code>null</code>.
   * @param sName
   *        Name of the component. May not be <code>null</code>.
   * @return The newly created record component.
   * @throws IllegalStateException
   *         If this is not a record type.
   * @since 4.2.0
   */
  @NonNull
  public JRecordComponent recordComponent (@NonNull final AbstractJType aType, @NonNull final String sName)
  {
    ValueEnforcer.notNull (aType, "Type");
    ValueEnforcer.notNull (sName, "Name");

    if (!isRecord ())
      throw new IllegalStateException ("recordComponent() is only valid for record types");

    final JRecordComponent comp = new JRecordComponent (this, aType, sName, false);
    m_aRecordComponents.add (comp);
    return comp;
  }

  /**
   * Adds a component to this record using a Class reference.
   *
   * @param aType
   *        Type of the component. May not be <code>null</code>.
   * @param sName
   *        Name of the component. May not be <code>null</code>.
   * @return The newly created record component.
   * @throws IllegalStateException
   *         If this is not a record type.
   * @since 4.2.0
   */
  @NonNull
  public JRecordComponent recordComponent (@NonNull final Class <?> aType, @NonNull final String sName)
  {
    return recordComponent (owner ().ref (aType), sName);
  }

  /**
   * Adds a varargs component to this record. This must be the last component.
   *
   * @param aType
   *        The component type of the varargs array. May not be <code>null</code>.
   * @param sName
   *        Name of the component. May not be <code>null</code>.
   * @return The newly created record component.
   * @throws IllegalStateException
   *         If this is not a record type.
   * @since 4.2.0
   */
  @NonNull
  public JRecordComponent recordComponentVararg (@NonNull final AbstractJType aType, @NonNull final String sName)
  {
    ValueEnforcer.notNull (aType, "Type");
    ValueEnforcer.notNull (sName, "Name");

    if (!isRecord ())
      throw new IllegalStateException ("recordComponentVararg() is only valid for record types");

    final JRecordComponent comp = new JRecordComponent (this, aType.array (), sName, true);
    m_aRecordComponents.add (comp);
    return comp;
  }

  /**
   * @return The modifiable list of record components. Never <code>null</code>.
   * @since 4.2.0
   */
  @NonNull
  @ReturnsMutableObject
  public List <JRecordComponent> recordComponentsMutable ()
  {
    return m_aRecordComponents;
  }

  /**
   * @return The unmodifiable list of record components. Never <code>null</code>.
   * @since 4.2.0
   */
  @NonNull
  @ReturnsImmutableObject
  public List <JRecordComponent> recordComponents ()
  {
    return Collections.unmodifiableList (m_aRecordComponents);
  }

  /**
   * Creates a compact constructor for this record. A compact constructor has no parameter list and
   * is used for validation or normalization of record components.
   * <p>
   * Example:
   *
   * <pre>
   * public record Range (int lo, int hi)
   * {
   *   public Range
   *   {
   *     if (lo &gt; hi)
   *       throw new IllegalArgumentException ();
   *   }
   * }
   * </pre>
   *
   * @param nMods
   *        Modifiers for this constructor (typically {@link JMod#PUBLIC}).
   * @return The newly created compact constructor.
   * @throws IllegalStateException
   *         If this is not a record type or a compact constructor already exists.
   * @since 4.2.0
   */
  @NonNull
  public JMethod compactConstructor (final int nMods)
  {
    if (!isRecord ())
      throw new IllegalStateException ("compactConstructor() is only valid for record types");

    if (m_aCompactConstructor != null)
      throw new IllegalStateException ("Another compact constructor has already been defined");

    m_aCompactConstructor = new JMethod (nMods, this);
    return m_aCompactConstructor;
  }

  /**
   * @return The compact constructor for record types. May be <code>null</code>.
   * @since 4.2.0
   */
  @Nullable
  public JMethod compactConstructor ()
  {
    return m_aCompactConstructor;
  }

  @Override
  public String binaryName ()
  {
    if (getOuter () instanceof AbstractJClassContainer <?>)
      return ((AbstractJClassContainer <?>) getOuter ()).binaryName () + '$' + name ();

    // FIXME This is incorrect, e.g. for anonymous classes!
    return fullName ();
  }

  @Override
  public boolean isAbstract ()
  {
    return m_aMods.isAbstract ();
  }

  /**
   * Adds a field to the list of field members of this JDefinedClass.
   *
   * @param nMods
   *        Modifiers for this field
   * @param aType
   *        JType of this field
   * @param sName
   *        Name of this field
   * @return Newly generated field
   */
  public JFieldVar field (final int nMods, final AbstractJType aType, final String sName)
  {
    return field (nMods, aType, sName, null);
  }

  public JFieldVar field (final int nMods, final Class <?> aType, final String sName)
  {
    return field (nMods, owner ()._ref (aType), sName);
  }

  /**
   * Adds a field to the list of field members of this JDefinedClass.
   *
   * @param nMods
   *        Modifiers for this field.
   * @param aType
   *        JType of this field.
   * @param sName
   *        Name of this field.
   * @param aInit
   *        Initial value of this field.
   * @return Newly generated field
   */
  @NonNull
  public JFieldVar field (final int nMods,
                          @NonNull final AbstractJType aType,
                          @NonNull final String sName,
                          @Nullable final IVariableInitializer aInit)
  {
    ValueEnforcer.isFalse (m_aFields.containsKey (sName), () -> "trying to create the same field twice: " + sName);

    final JFieldVar f = new JFieldVar (this, JMods.forField (nMods), aType, sName, aInit);
    m_aFields.put (sName, f);
    return f;
  }

  @NonNull
  public JFieldVar field (final int nMods, final Class <?> aType, final String sName, final IJExpression aInit)
  {
    return field (nMods, owner ()._ref (aType), sName, aInit);
  }

  /**
   * Returns all the fields declared in this class.
   *
   * @return always non-null.
   */
  @NonNull
  public LinkedHashMap <String, com.helger.jcodemodel.JFieldVar> fieldsMutable ()
  {
    return m_aFields;
  }

  /**
   * Returns all the fields declared in this class. The returned {@link Map} is a read-only live
   * view.
   *
   * @return always non-null.
   */
  @NonNull
  public Map <String, com.helger.jcodemodel.JFieldVar> fields ()
  {
    return Collections.unmodifiableMap (fieldsMutable ());
  }

  /**
   * Removes a {@link JFieldVar} from this class.
   *
   * @param aField
   *        Field to be removed
   * @throws IllegalArgumentException
   *         if the given field is not a field on this class.
   */
  public void removeField (@NonNull final JFieldVar aField)
  {
    if (m_aFields.remove (aField.name ()) != aField)
      throw new IllegalArgumentException ("Failed to remove field " + aField);
  }

  /**
   * @param sName
   *        Field name to check. May be <code>null</code>.
   * @return <code>true</code> if such a field is contained, <code>false</code> otherwise.
   */
  public boolean containsField (@Nullable final String sName)
  {
    return (sName != null) && m_aFields.containsKey (sName);
  }

  void internalRenameField (@NonNull final String sOldName,
                            @NonNull final String sNewName,
                            final com.helger.jcodemodel.@NonNull JFieldVar aField)
  {
    if (m_aFields.remove (sOldName) == null)
      throw new IllegalArgumentException ("Failed to remove field with name '" +
                                          sOldName +
                                          "' for replacement with field with name '" +
                                          sNewName +
                                          "'");
    m_aFields.put (sNewName, aField);
  }

  /// @return a new lazy-initiliazed value.
  /// This will fail for non- [EClassType.CLASS] class.
  public JLazy lazy (final AbstractJClass expressionType, final String methodName)
  {
    return new JLazy (this, expressionType, methodName);
  }

  /// @return a new lazy-initiliazed value.
  /// This will fail for non- [EClassType.CLASS] class.
  public JLazy lazy (final Class <?> expressionType, final String methodName)
  {
    return new JLazy (this, expressionType, methodName);
  }

  /**
   * Creates, if necessary, and returns the static initializer for this class.
   *
   * @return JBlock containing initialization statements for this class
   */
  @NonNull
  public JBlock init ()
  {
    if (m_aStaticInit == null)
    {
      m_aStaticInit = new JBlock ();
    }
    return m_aStaticInit;
  }

  /**
   * Creates, if necessary, and returns the instance initializer for this class.
   *
   * @return JBlock containing initialization statements for this class
   */
  @NonNull
  public JBlock instanceInit ()
  {
    if (m_aInstanceInit == null)
    {
      m_aInstanceInit = new JBlock ();
    }
    return m_aInstanceInit;
  }

  private static final EnumSet <EClassType> CONSTRUCTOR_ALLOWED_TYPES = EnumSet.of (EClassType.CLASS,
                                                                                    EClassType.ENUM,
                                                                                    EClassType.RECORD);

  /**
   * Adds a constructor to this class.
   *
   * @param nMods
   *        Modifiers for this constructor
   * @return Newly created {@link JMethod}
   */
  @NonNull
  public JConstructor constructor (final int nMods)
  {
    if (!CONSTRUCTOR_ALLOWED_TYPES.contains (getClassType ()))
    {
      throw new IllegalStateException ("cant create a constructor for class " +
                                       fullName () +
                                       " type " +
                                       getClassType () +
                                       ", allowed types : " +
                                       CONSTRUCTOR_ALLOWED_TYPES);
    }
    final JConstructor c = switch (getClassType ())
    {
      case RECORD -> new JRecordConstructor (nMods, this);
      case ENUM -> new JEnumConstructor (nMods, this);
      default -> new JConstructor (nMods, this);
    };
    m_aConstructors.add (c);
    return c;
  }

  /**
   * @return an iterator that walks the constructors defined in this class.
   */
  @NonNull
  public Iterator <JConstructor> constructors ()
  {
    return m_aConstructors.iterator ();
  }

  /**
   * @return a stream of the declared constructors
   */
  public Stream <JConstructor> constructorsStream ()
  {
    return m_aConstructors.stream ();
  }

  /**
   * Looks for a method that has the specified method signature and return it.
   *
   * @param aArgTypes
   *        Signature to search
   * @return <code>null</code> if not found.
   */
  @Nullable
  public JMethod getConstructor (@NonNull final AbstractJType [] aArgTypes)
  {
    for (final JMethod m : m_aConstructors)
    {
      if (m.hasSignature (aArgTypes))
        return m;
    }
    return null;
  }

  /**
   * Add a method to the list of method members of this JDefinedClass instance.
   *
   * @param nMods
   *        Modifiers for this method
   * @param aType
   *        Return type for this method
   * @param sName
   *        Name of the method
   * @return Newly generated {@link JMethod}
   */
  @NonNull
  public JMethod method (final int nMods, @NonNull final AbstractJType aType, @NonNull final String sName)
  {
    // XXX problems caught in M constructor
    final JMethod m = new JMethod (this, nMods, aType, sName);
    m_aMethods.add (m);
    return m;
  }

  @NonNull
  public JMethod method (final int nMods, final Class <?> aType, final String sName)
  {
    return method (nMods, owner ()._ref (aType), sName);
  }

  /**
   * @return the methods defined in this class.
   */
  @NonNull
  public Collection <JMethod> methods ()
  {
    return m_aMethods;
  }

  /**
   * Looks for a method that has the specified method signature and return it.
   *
   * @param sName
   *        Method name to search
   * @param aArgTypes
   *        Signature to search
   * @return <code>null</code> if not found.
   */
  @Nullable
  public JMethod getMethod (final String sName, final AbstractJType [] aArgTypes)
  {
    for (final JMethod m : m_aMethods)
    {
      if (m.name ().equals (sName))
      {
        if (m.hasSignature (aArgTypes))
          return m;
      }
    }
    return null;
  }

  public LinkedHashSet <IJDeclaration> getExtraDeclarations ()
  {
    return m_sExtraDeclarations;
  }

  /**
   * @return <code>true</code> if a header comment (before the package) is present,
   *         <code>false</code> if not.
   */
  public boolean hasHeaderComment ()
  {
    return m_aHeaderComment != null;
  }

  /**
   * @return The optional header comment that is emitted BEFORE the package (so e.g. for license
   *         headers). Never <code>null</code>.
   */
  @NonNull
  public JDocComment headerComment ()
  {
    if (m_aHeaderComment == null)
    {
      m_aHeaderComment = new JDocComment (owner ());
    }
    return m_aHeaderComment;
  }

  @Override
  @NonNull
  public JDocComment javadoc ()
  {
    if (m_aJDoc == null)
    {
      m_aJDoc = new JDocComment (owner ());
    }
    return m_aJDoc;
  }

  /**
   * Mark this file as hidden, so that this file won't be generated. <br>
   * This feature could be used to generate code that refers to class X, without actually generating
   * X.java.
   */
  public void hide ()
  {
    m_bHideFile = true;
  }

  public boolean isHidden ()
  {
    return m_bHideFile;
  }

  @Override
  public void declare (@NonNull final IJFormatter f)
  {
    // Java docs
    if (m_aJDoc != null)
    {
      f.newline ().generable (m_aJDoc);
    }

    // Class annotations
    if (m_aAnnotations != null)
    {
      for (final JAnnotationUse aAnnotation : m_aAnnotations)
      {
        f.generable (aAnnotation).newline ();
      }
    }

    // Modifiers (private, protected, public)
    // Type of class (class, interface, enum, @interface, record)
    // Name of the class
    // Class wildcards
    f.generable (m_aMods).print (getClassType ().declarationToken ()).id (name ()).declaration (m_aGenerifiable);

    // For records, output the component list
    if (isRecord ())
    {
      f.print ('(');
      boolean bFirst = true;
      for (final JRecordComponent comp : m_aRecordComponents)
      {
        if (bFirst)
        {
          bFirst = false;
        }
        else
        {
          f.print (',');
        }
        f.generable (comp);
      }
      f.print (')');
    }

    // If a super class is defined and is not "Object"
    // Note: Records cannot extend classes (they implicitly extend java.lang.Record)
    boolean bHasSuperClass = false;
    if (!isRecord () && (m_aSuperClass != null) && (m_aSuperClass != owner ().ref (Object.class)))
    {
      bHasSuperClass = true;
      f.newline ().indent ().print ("extends").generable (m_aSuperClass).newline ().outdent ();
    }

    // Add all interfaces
    if (!m_aInterfaces.isEmpty ())
    {
      if (!bHasSuperClass)
      {
        f.newline ();
      }
      f.indent ().print (isInterface () ? "extends" : "implements");
      f.generable (m_aInterfaces);
      f.newline ().outdent ();
    }

    if (!m_aPermited.isEmpty ())
    {
      f.print ("permits");
      boolean first = true;
      for (final AbstractJClass ajc : m_aPermited)
      {
        if (!first)
        {
          f.print (',');
        }
        ajc.erasure ().generate (f);
        first = false;
      }
    }

    declareBody (f);
  }

  /**
   * prints the body of a class.
   *
   * @param f
   *        Formatter to use
   */
  protected void declareBody (@NonNull final IJFormatter f)
  {
    f.print ('{').newline ().indent ();
    boolean bFirst = true;

    if (!m_aEnumConstantsByName.isEmpty ())
    {
      for (final JEnumConstant c : m_aEnumConstantsByName.values ())
      {
        if (bFirst)
        {
          bFirst = false;
        }
        else
        {
          f.print (',').newline ();
        }
        f.declaration (c);
      }
      f.print (';').newline ();
    }

    // All fields
    for (final com.helger.jcodemodel.JFieldVar field : m_aFields.values ())
    {
      f.declaration (field);
    }

    // Static init
    if (m_aStaticInit != null)
    {
      f.newline ().print ("static").statement (m_aStaticInit);
    }

    // Instance init
    if (m_aInstanceInit != null)
    {
      f.newline ().statement (m_aInstanceInit);
    }

    // Compact constructor for records (special syntax without parameter list)
    if (m_aCompactConstructor != null)
    {
      f.newline ();
      // Output javadoc if present
      if (m_aCompactConstructor.hasJavadoc ())
      {
        f.generable (m_aCompactConstructor.javadoc ());
      }
      // Output annotations
      for (final JAnnotationUse annotation : m_aCompactConstructor.annotations ())
      {
        f.generable (annotation).newline ();
      }
      // Output modifiers and name only (no parentheses)
      f.generable (m_aCompactConstructor.mods ()).id (name ());
      // Output body
      f.statement (m_aCompactConstructor.body ());
    }

    // All regular constructors
    for (final JMethod m : m_aConstructors)
    {
      f.newline ().declaration (m);
    }

    // All regular methods
    for (final JMethod m : m_aMethods)
    {
      f.newline ().declaration (m);
    }

    // All inner classes
    if (m_aClasses != null)
    {
      for (final JDefinedClass dc : m_aClasses.values ())
      {
        f.newline ().declaration (dc);
      }
    }

    // Hacks...
    if (m_sDirectBlock != null)
    {
      f.print (m_sDirectBlock);
    }

    // extra declarations
    for (final IJDeclaration ijd : m_sExtraDeclarations)
    {
      f.newline ().declaration (ijd);
    }

    f.outdent ().print ('}').newline ();
  }

  /**
   * Places the given string directly inside the generated class. This method can be used to add
   * methods/fields that are not generated by CodeModel. This method should be used only as the last
   * resort.
   *
   * @param string
   *        Direct code block
   */
  public void direct (@Nullable final String string)
  {
    if (m_sDirectBlock == null)
    {
      m_sDirectBlock = string;
    }
    else
      if (string != null)
      {
        m_sDirectBlock += string;
      }
  }

  @Override
  @NonNull
  public final JPackage _package ()
  {
    IJClassContainer <?> p = getOuter ();
    while (!(p instanceof JPackage))
    {
      p = p.parentContainer ();
    }
    return (JPackage) p;
  }

  @Override
  @NonNull
  public JTypeVar generify (@NonNull final String sName)
  {
    return m_aGenerifiable.generify (sName);
  }

  @Override
  @NonNull
  public JTypeVar generify (@NonNull final String sName, @NonNull final Class <?> aBoundClass)
  {
    return m_aGenerifiable.generify (sName, aBoundClass);
  }

  @Override
  @NonNull
  public JTypeVar generify (@NonNull final String sName, @NonNull final AbstractJClass aBoundClass)
  {
    return m_aGenerifiable.generify (sName, aBoundClass);
  }

  @Override
  @NonNull
  public JTypeVar [] typeParams ()
  {
    return m_aGenerifiable.typeParams ();
  }

  @Override
  protected AbstractJClass substituteParams (final JTypeVar [] aVariables,
                                             final List <? extends AbstractJClass> aBindings)
  {
    return this;
  }

  @Override
  @NonNull
  public JAnnotationUse annotate (@NonNull final Class <? extends Annotation> aClazz)
  {
    return annotate (owner ().ref (aClazz));
  }

  @Override
  @NonNull
  public JAnnotationUse annotate (@NonNull final AbstractJClass aClazz)
  {
    if (m_aAnnotations == null)
    {
      m_aAnnotations = new ArrayList <> ();
    }
    final JAnnotationUse a = new JAnnotationUse (aClazz);
    m_aAnnotations.add (a);
    return a;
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
  public Collection <JAnnotationUse> annotations ()
  {
    return Collections.unmodifiableList (annotationsMutable ());
  }

  @Nullable
  public JAnnotationUse getAnnotation (final Class <?> aAnnotationClass)
  {
    if (m_aAnnotations != null)
    {
      for (final JAnnotationUse jannotation : m_aAnnotations)
      {
        final AbstractJClass jannotationClass = jannotation.getAnnotationClass ();
        if (!jannotationClass.isError ())
        {
          final String sQualifiedName = jannotationClass.fullName ();
          if ((sQualifiedName != null) && sQualifiedName.equals (aAnnotationClass.getName ()))
            return jannotation;
        }
      }
    }
    return null;
  }

  @Override
  @NonNull
  protected JDefinedClass createInnerClass (final int nMods, final EClassType eClassType, final String sName)
  {
    return new JDefinedClass (this, nMods, sName, eClassType);
  }

  /**
   * Returns true if this class or it's inner classes contains references to error-types.
   *
   * @return <code>true</code> if an error type is contained, <code>false</code> otherwise
   * @see JErrorClass
   */
  public boolean containsErrorTypes ()
  {
    return JFormatter.containsErrorTypes (this);
  }

  @Override
  public JDefinedClass emod (final EMod emod, final EMod... emods)
  {
    mods ().emod (isInterface () ? EMod.ALLOWED_INTERFACE : EMod.ALLOWED_CLASS, emod, emods);
    return this;
  }

  @Override
  public JDefinedClass removeEMod (final EMod... emods)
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
}
