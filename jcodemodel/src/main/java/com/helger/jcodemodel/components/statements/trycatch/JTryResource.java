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
package com.helger.jcodemodel.components.statements.trycatch;

import org.jspecify.annotations.NonNull;

import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.AbstractJTypeUse;
import com.helger.jcodemodel.components.IJExpression;
import com.helger.jcodemodel.components.IJGenerable;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.modifiers.JMods;
import com.helger.jcodemodel.components.statements.JTryBlock;
import com.helger.jcodemodel.components.variables.JBlockVar;
import com.helger.jcodemodel.components.variables.JVar;

/**
 * This class represents a single resources that is used in try-with-resources statement. See
 * {@link JTryBlock}.
 *
 * @author Philip Helger
 * @since 3.2.3
 */
public class JTryResource implements IJGenerable
{
  private final JVar m_aVar;

  /**
   * when set to true, the jvar is already defined and should only be <em>generated</em>
   */
  private final boolean m_bReuse;

  public JTryResource (@NonNull final AbstractJTypeUse aType,
                       @NonNull final String sName,
                       @NonNull final IJExpression aInitExpr)
  {
    this (JMod.FINAL, aType, sName, aInitExpr);
  }

  public JTryResource (final int nMods,
                       @NonNull final AbstractJTypeUse aType,
                       @NonNull final String sName,
                       @NonNull final IJExpression aInitExpr)
  {
    m_aVar = new JBlockVar (JMods.forVar (nMods), aType, sName, aInitExpr);
    m_bReuse = false;
  }

  public JTryResource (@NonNull final JVar aVar)
  {
    m_aVar = aVar;
    m_bReuse = true;
  }

  @NonNull
  public JVar var ()
  {
    return m_aVar;
  }

  @Override
  public void generate (@NonNull final IJFormatter aFormatter)
  {
    if (m_bReuse)
    {
      aFormatter.generable (m_aVar);
    }
    else
    {
      aFormatter.var (m_aVar);
    }
  }
}
