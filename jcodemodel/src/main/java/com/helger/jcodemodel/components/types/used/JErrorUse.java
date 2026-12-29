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

import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.exceptions.JErrorClassUsedException;

/**
 * A special {@link AbstractReferenceUse} that represents an error class.
 * <p>
 * Error-types represents holes or placeholders that can't be filled. {@code JErrorClass} differs
 * from {@code JDirectClass} class in that it should never be used in generated code. References to
 * error-classes can be used in hidden class-models. Such classes should never be actually written
 * but can be somehow used during code generation. Use {@code JCodeModel#buildsErrorTypeRefs} method
 * to test if your generated Java-sources contains references to error-types.
 * <p>
 * You should probably always check generated code with {@code JCodeModel#buildsErrorTypeRefs}
 * method if you use any error-types.
 * <p>
 * Most of {@code JErrorClass} methods throws {@code JErrorClassUsedException} unchecked exceptions.
 * Be careful and use {@link AbstractJTypeUse#isError() AbstractJType#isError} method to check for
 * error-types before actually using it's methods.
 *
 * @see JCodeModel#buildsErrorTypeRefs()
 * @see JCodeModel#errorClass(String)
 * @author Victor Nazarov
 */
public class JErrorUse extends AbstractReferenceUse
{
  private final String m_sMessage;
  private final String m_sName;

  protected JErrorUse (@NonNull final JCodeModel aOwner, @NonNull final String sMessage)
  {
    this (aOwner, sMessage, null);
  }

  public JErrorUse (@NonNull final JCodeModel aOwner, @NonNull final String sMessage, @Nullable final String sName)
  {
    super (aOwner);
    m_sMessage = sMessage;
    m_sName = sName;
  }

  @Override
  @Nullable
  public String name ()
  {
    return m_sName;
  }

  @Override
  @NonNull
  public String fullName ()
  {
    throw new JErrorClassUsedException (m_sMessage);
  }

  @Override
  @NonNull
  public JPackage _package ()
  {
    throw new JErrorClassUsedException (m_sMessage);
  }

  @Override
  @NonNull
  public AbstractReferenceUse _extends ()
  {
    throw new JErrorClassUsedException (m_sMessage);
  }

  @Override
  @NonNull
  public Iterator <AbstractReferenceUse> _implements ()
  {
    throw new JErrorClassUsedException (m_sMessage);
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
    return true;
  }

  @NonNull
  public String getMessage ()
  {
    return m_sMessage;
  }

  @Override
  @NonNull
  protected AbstractReferenceUse substituteParams (@NonNull final JUseVar [] aVariables,
                                             @NonNull final List <? extends AbstractReferenceUse> aBindings)
  {
    return this;
  }
}
