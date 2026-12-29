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
import java.util.Collection;

import org.jspecify.annotations.NonNull;

import com.helger.jcodemodel.IJAnnotationWriter;
import com.helger.jcodemodel.TypedAnnotationWriter;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;

/**
 * Annotatable program elements.
 *
 * @author Kohsuke Kawaguchi
 */
public interface IJAnnotatable
{
  /**
   * Adds an annotation to this program element.
   *
   * @param aClazz
   *        The annotation class to annotate the program element with
   * @return Newly created {@link JAnnotationUse}
   */
  @NonNull
  JAnnotationUse annotate (@NonNull AbstractReferenceUse aClazz);

  /**
   * Adds an annotation to this program element.
   *
   * @param aClazz
   *        The annotation class to annotate the program element with
   * @return Newly created {@link JAnnotationUse}
   */
  @NonNull
  JAnnotationUse annotate (@NonNull Class <? extends Annotation> aClazz);

  /**
   * Adds an annotation to this program element and returns a type-safe writer to fill in the values
   * of such annotations.
   *
   * @param aClazz
   *        Source class
   * @return Instance of the source class
   * @param <W>
   *        Implementation type
   */
  @NonNull
  default <W extends IJAnnotationWriter <? extends Annotation>> W annotate2 (@NonNull final Class <W> aClazz)
  {
    return TypedAnnotationWriter.create (aClazz, this);
  }

  /**
   * Read-only live view of all annotations on this {@link IJAnnotatable}
   *
   * @return Can be empty but never <code>null</code>.
   */
  @NonNull
  Collection <JAnnotationUse> annotations ();
}
