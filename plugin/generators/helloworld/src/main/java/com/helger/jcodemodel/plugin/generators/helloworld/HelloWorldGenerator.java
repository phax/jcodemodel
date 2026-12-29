/*
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.jcodemodel.plugin.generators.helloworld;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.exceptions.JCodeModelException;
import com.helger.jcodemodel.plugin.maven.ICodeModelBuilder;
import com.helger.jcodemodel.plugin.maven.ISourcedInputStream;
import com.helger.jcodemodel.plugin.maven.generators.JCMGen;

@JCMGen
public class HelloWorldGenerator implements ICodeModelBuilder
{

  private static final Logger log = LoggerFactory.getLogger (HelloWorldGenerator.class);

  protected String m_sRootPackage = "com.helger.tests.helloworld";
  private String m_sClassHeader = "";
  protected String className = "Hello";
  protected String value = "world";

  @Override
  public void configure (final Map <String, String> params)
  {
    className = params.getOrDefault ("name", className);
    value = params.getOrDefault ("value", value);
  }

  protected String fieldName ()
  {
    return "value";
  }

  @Override
  public void build (final JCodeModel model, final ISourcedInputStream source) throws JCodeModelException
  {
    if (source != ISourcedInputStream.NULL)
    {
      log.warn ("generator " +
                getClass ().getSimpleName () +
                " received a source " +
                source +
                " which is discarded. If multiple sources are provided, this may lead to runtime error");
    }
    final JDefinedClass cl = model._class (expandClassName (className));
    if (m_sClassHeader != null && !m_sClassHeader.isBlank ())
    {
      cl.headerComment ().add (m_sClassHeader);
    }
    cl.field (JMod.PUBLIC, model._ref (String.class), fieldName (), JExpr.lit (value));
  }

  @Override
  public void setRootPackage (final String rootPackage)
  {
    m_sRootPackage = rootPackage;
  }

  @Override
  public String getRootPackage ()
  {
    return m_sRootPackage;
  }

  @Override
  public void setClassHeader (final String header)
  {
    m_sClassHeader = header;
  }

  public String getClassHeader ()
  {
    return m_sClassHeader;
  }

}
