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

import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.IVariableInitializer;
import com.helger.jcodemodel.components.JExpr;

/// Represents the initialization of an array variable.
/// 
/// It is the right part of the initialization in eg :
/// ```java
/// String [] stringArray = { "h", "e", "l", "l" };
/// ```
public class JArrayInit implements IVariableInitializer
{
  @NonNull
  private final List <IVariableInitializer> m_aElements;

  /// @param elements
  ///        The expressions to initialize an array with. If null or empty, none is added ; otherwise
  ///        non null elements are added, and null elements are replaced with the
  ///        [null expression][JExpr#_null()]
  public JArrayInit (@Nullable final IVariableInitializer... elements)
  {
    m_aElements = convertElements (elements);
  }

  @NonNull
  static List <IVariableInitializer> convertElements (@Nullable final IVariableInitializer [] elements)
  {
    if (elements == null || elements.length == 0)
      return List.of ();
    return Stream.of (elements).map (e -> e != null ? e : JExpr._null ()).toList ();
  }

  @Override
  public void generate (@NonNull final IJFormatter f)
  {
    f.print ('{');
    f.generable (m_aElements, ",", f.settings ().wrap.variables.array);
    f.print ('}');
  }
}
