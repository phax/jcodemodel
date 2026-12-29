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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.junit.After;
import org.junit.Test;

import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;
import com.helger.jcodemodel.components.types.used.JNarrowedUse;

/**
 * Test class for class {@link AbstractJTypeUse}
 *
 * @author Victor Nazarov &lt;asviraspossible@gmail.com&gt;
 */
public final class AbstractJTypeTest
{
  private static final class AssignmentTypes
  {
    private final AbstractReferenceUse m_aVariable;
    private final AbstractReferenceUse m_aValue;

    public AssignmentTypes (final AbstractReferenceUse aVariable, final AbstractReferenceUse aValue)
    {
      m_aVariable = aVariable;
      m_aValue = aValue;
    }
  }

  private List <AbstractReferenceUse> freshTypes = new ArrayList <> ();
  private List <AssignmentTypes> freshAssignableTypes = new ArrayList <> ();

  private void _registerType (final AbstractReferenceUse type)
  {
    freshTypes.add (type);
  }

  @NonNull
  private List <AbstractReferenceUse> _refreshTypes ()
  {
    final List <AbstractReferenceUse> result = freshTypes;
    freshTypes = new ArrayList <> ();
    return result;
  }

  @NonNull
  private List <AssignmentTypes> _refreshAssignableTypes ()
  {
    final List <AssignmentTypes> result = freshAssignableTypes;
    freshAssignableTypes = new ArrayList <> ();
    return result;
  }

  private void _assertIsAssignableInTopLevelPositionOnly (final AbstractReferenceUse variable, final AbstractReferenceUse value)
  {
    final boolean result = variable.isAssignableFrom (value);
    // System.out.println(variable + ".isAssignableFrom(" + value + ") == " +
    // result);
    assertTrue ("Expecting " + variable + " to be assignable from " + value, result);
  }

  private void _assertIsAssignable (final AbstractReferenceUse variable, final AbstractReferenceUse value)
  {
    freshAssignableTypes.add (new AssignmentTypes (variable, value));
    _assertIsAssignableInTopLevelPositionOnly (variable, value);
  }

  private void _assertIsNotAssignable (final AbstractReferenceUse variable, final AbstractReferenceUse value)
  {
    final boolean result = variable.isAssignableFrom (value);
    // System.out.println(variable + ".isAssignableFrom (" + value + ") == " +
    // result);
    assertFalse ("Expecting " + variable + " not to be assignable from " + value, result);
  }

  @After
  public void cleanup ()
  {
    _refreshTypes ();
    _refreshAssignableTypes ();
  }

  @Test
  public void testIsAssignableFromSmoke ()
  {
    final JCodeModel codeModel = JCodeModel.createUnified ();
    final AbstractReferenceUse _Object = codeModel.ref (Object.class);
    final AbstractReferenceUse _Integer = codeModel.ref (Integer.class);
    final AbstractReferenceUse _List = codeModel.ref (List.class);

    _assertIsAssignable (_Object, _Integer);
    _assertIsNotAssignable (_Integer, _Object);
    _assertIsNotAssignable (_Integer, _List);
    _assertIsNotAssignable (_List, _Integer);
    _assertIsAssignable (_Object, _List);
    _assertIsNotAssignable (_List, _Object);

    _assertIsAssignable (_List.narrow (_Integer), _List.narrow (_Integer));
    _assertIsNotAssignable (_List.narrow (_Object), _List.narrow (_Integer));
    _assertIsNotAssignable (_List.narrow (_Integer), _List.narrow (_Object));
    _assertIsAssignable (_List.narrow (_Object.wildcardExtends ()), _List.narrow (_Integer));
    _assertIsAssignable (_List.narrow (_Object.wildcardExtends ()), _List.narrow (_Integer.wildcardExtends ()));
    _assertIsAssignable (_List.narrow (_Integer.wildcardSuper ()), _List.narrow (_Object));
    _assertIsAssignable (_List.narrow (_Integer.wildcardSuper ()), _List.narrow (_Object.wildcardSuper ()));
    _assertIsNotAssignable (_List.narrow (_Integer.wildcardSuper ()), _List.narrow (_Integer.wildcardExtends ()));
    _assertIsNotAssignable (_List.narrow (_Integer.wildcardExtends ()), _List.narrow (_Integer.wildcardSuper ()));

    _assertIsNotAssignable (_List.narrow (_List), _List.narrow (_List.narrow (_Integer)));
    _assertIsAssignable (_List.narrow (_List.wildcardExtends ()), _List.narrow (_List.narrow (_Integer)));

    // List<? extends List<Object>> list1 = (List<List>)list2
    _assertIsNotAssignable (_List.narrow (_List.narrow (_Object).wildcardExtends ()), _List.narrow (_List));

    // List<? super List<List<List>>> list1 = (List<List<? super List>>)list2
    _assertIsNotAssignable (_List.narrow (_List.narrow (_List.narrow (_List)).wildcardSuper ()),
                            _List.narrow (_List.narrow (_List.wildcardSuper ())));
  }

  @Test
  public void testIsAssignableFromRandomized ()
  {
    final JCodeModel codeModel = JCodeModel.createUnified ();
    final AbstractReferenceUse _Object = codeModel.ref (Object.class);
    final AbstractReferenceUse _Integer = codeModel.ref (Integer.class);
    final AbstractReferenceUse _List = codeModel.ref (List.class);

    _registerType (_Object);
    _registerType (_Integer);
    _registerType (_List);

    for (int i = 0; i < 2; i++)
    {
      for (final AbstractReferenceUse type : _refreshTypes ())
      {
        _assertIsAssignable (_Object, type);
        _assertIsAssignable (type, type);

        _registerType (_List.narrow (type));
        _registerType (_List.narrow (type.wildcardExtends ()));
        _registerType (_List.narrow (type.wildcardSuper ()));

        _assertIsAssignableInTopLevelPositionOnly (_List.narrow (type), _List);
        _assertIsAssignable (_List, _List.narrow (type));

        _assertIsAssignable (_List.narrow (type), _List.narrow (type));
        _assertIsAssignable (_List.narrow (type.wildcardExtends ()), _List.narrow (type));
        _assertIsNotAssignable (_List.narrow (type.wildcardExtends ()), _List.narrow (type.wildcardSuper ()));
        _assertIsNotAssignable (_List.narrow (type.wildcardSuper ()), _List.narrow (type.wildcardExtends ()));
        _assertIsAssignable (_List.narrow (type.wildcardSuper ()), _List.narrow (type));
      }
      for (final AssignmentTypes assignment : _refreshAssignableTypes ())
      {
        if (!assignment.m_aValue.equals (assignment.m_aVariable))
        {
          _assertIsNotAssignable (_List.narrow (assignment.m_aVariable), _List.narrow (assignment.m_aValue));
        }
        _assertIsAssignable (_List.narrow (assignment.m_aVariable.wildcardExtends ()),
                             _List.narrow (assignment.m_aValue));
        _assertIsAssignable (_List.narrow (assignment.m_aVariable.wildcardExtends ()),
                             _List.narrow (assignment.m_aValue.wildcardExtends ()));
        _assertIsAssignable (_List.narrow (assignment.m_aValue.wildcardSuper ()),
                             _List.narrow (assignment.m_aVariable));
        _assertIsAssignable (_List.narrow (assignment.m_aValue.wildcardSuper ()),
                             _List.narrow (assignment.m_aVariable.wildcardSuper ()));
      }
    }
  }

  @Test
  public void testNarrowSimple ()
  {
    final JCodeModel codeModel = JCodeModel.createUnified ();
    final AbstractReferenceUse aList = codeModel.ref (List.class);
    final JNarrowedUse cls = aList.narrow (aList.narrow (codeModel.ref (Integer.class)));
    assertEquals ("List<List<Integer>>", cls.name ());
  }
}
