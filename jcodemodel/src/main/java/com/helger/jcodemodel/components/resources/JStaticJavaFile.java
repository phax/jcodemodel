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
package com.helger.jcodemodel.components.resources;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

import javax.tools.JavaFileObject;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.WillNotClose;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.nonblocking.NonBlockingBufferedReader;
import com.helger.base.io.nonblocking.NonBlockingBufferedWriter;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.types.used.AbstractReferenceUse;
import com.helger.jcodemodel.components.types.used.JUseVar;
import com.helger.jcodemodel.util.JCSecureLoader;

/**
 * Statically generated Java source file.
 * <p>
 * This {@link AbstractJResourceFile} implementation will generate a Java source file by copying the
 * source code from a resource.
 * <p>
 * While copying a resource, we look for a package declaration and replace it with the target
 * package name. This allows the static Java source code to have an arbitrary package declaration.
 * <p>
 * You can also use the getJClass method to obtain a {@link AbstractReferenceUse} object that represents
 * the static file. This allows the client code to refer to the class from other CodeModel generated
 * code.
 * <p>
 * Note that because we don't parse the static Java source code, the returned {@link AbstractReferenceUse}
 * object doesn't respond to methods like "isInterface" or "_extends",
 *
 * @author Kohsuke Kawaguchi (kohsuke.kawaguchi@sun.com)
 */
public class JStaticJavaFile extends AbstractJResourceFile
{
  public static final String JAVA_FILE_EXTENSION = JavaFileObject.Kind.SOURCE.extension;

  private final JPackage m_aPkg;
  private final String m_sClassName;
  private final URL m_aSource;
  private final JStaticClass m_aClazz;
  private final Function <String, String> m_aFilter;
  private final Charset m_aEncoding;

  public JStaticJavaFile (@NonNull final JPackage aPkg,
                          @NonNull final String sClassName,
                          @NonNull final String sResourceName,
                          @NonNull final Charset aEncoding)
  {
    this (aPkg,
          sClassName,
          JCSecureLoader.getClassClassLoader (JStaticJavaFile.class).getResource (sResourceName),
          null,
          aEncoding);
  }

  public JStaticJavaFile (@NonNull final JPackage aPkg,
                          @NonNull final String sClassName,
                          @NonNull final URL aSource,
                          @Nullable final Function <String, String> aFilter,
                          @NonNull final Charset aEncoding)
  {
    super (sClassName + JAVA_FILE_EXTENSION);
    m_aPkg = ValueEnforcer.notNull (aPkg, "Package");
    m_aClazz = new JStaticClass ();
    m_sClassName = ValueEnforcer.notEmpty (sClassName, "ClassName");
    m_aSource = ValueEnforcer.notNull (aSource, "Source");
    m_aFilter = aFilter;
    m_aEncoding = ValueEnforcer.notNull (aEncoding, "Encoding");
  }

  /**
   * @return a class object that represents a statically generated code.
   */
  @NonNull
  public final AbstractReferenceUse getJClass ()
  {
    return m_aClazz;
  }

  @Override
  public final boolean isResource ()
  {
    return false;
  }

  @NonNull
  public final Charset getEncoding ()
  {
    return m_aEncoding;
  }

  @Override
  public void build (@NonNull @WillNotClose final OutputStream aOS) throws IOException
  {
    final Function <String, String> aFilter = _createLineFilter ();
    int nLineNumber = 1;

    try (final InputStream aIS = m_aSource.openStream ();
         final NonBlockingBufferedReader r = new NonBlockingBufferedReader (new InputStreamReader (aIS, m_aEncoding));
         final PrintWriter w = new PrintWriter (new NonBlockingBufferedWriter (new OutputStreamWriter (aOS,
                                                                                                       m_aEncoding))))
    {
      String sLine;
      while ((sLine = r.readLine ()) != null)
      {
        sLine = aFilter.apply (sLine);
        if (sLine != null)
          w.println (sLine);
        nLineNumber++;
      }
    }
    catch (final Exception e)
    {
      throw new IOException ("unable to process " + m_aSource + " line:" + nLineNumber + "\n" + e.getMessage ());
    }
  }

  /**
   * Creates a {@link ILineFilter}.
   * <p>
   * A derived class can override this method to process the contents of the source file.
   */
  @NonNull
  private Function <String, String> _createLineFilter ()
  {
    // this filter replaces the package declaration.
    final Function <String, String> f = sLine -> {
      if (sLine.startsWith ("package "))
      {
        // replace package decl
        if (m_aPkg.isUnnamed ())
          return null;
        return "package " + m_aPkg.name () + ";";
      }
      return sLine;
    };
    if (m_aFilter == null)
      return f;

    return sLine -> {
      String ret = m_aFilter.apply (sLine);
      if (ret != null)
        ret = f.apply (ret);
      return ret;
    };
  }

  private class JStaticClass extends AbstractReferenceUse
  {
    private final JUseVar [] typeParams;

    JStaticClass ()
    {
      super (m_aPkg.owner ());
      // TODO: allow those to be specified
      typeParams = new JUseVar [0];
    }

    @Override
    public String name ()
    {
      return m_sClassName;
    }

    @Override
    @NonNull
    public String fullName ()
    {
      if (m_aPkg.isUnnamed ())
        return m_sClassName;
      return m_aPkg.name () + '.' + m_sClassName;
    }

    @Override
    @NonNull
    public JPackage _package ()
    {
      return m_aPkg;
    }

    @Override
    public AbstractReferenceUse _extends ()
    {
      throw new UnsupportedOperationException ();
    }

    @Override
    public Iterator <AbstractReferenceUse> _implements ()
    {
      throw new UnsupportedOperationException ();
    }

    @Override
    public boolean isInterface ()
    {
      throw new UnsupportedOperationException ();
    }

    @Override
    public boolean isAbstract ()
    {
      throw new UnsupportedOperationException ();
    }

    @Override
    public JUseVar [] typeParams ()
    {
      return typeParams;
    }

    @Override
    protected AbstractReferenceUse substituteParams (final JUseVar [] variables,
                                               final List <? extends AbstractReferenceUse> bindings)
    {
      return this;
    }
  }
}
