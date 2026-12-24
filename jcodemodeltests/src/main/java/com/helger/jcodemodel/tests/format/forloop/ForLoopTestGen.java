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
package com.helger.jcodemodel.tests.format.forloop;

import com.helger.jcodemodel.compile.annotation.TestJCM;
import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.statements.JForLoop;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.components.variables.JBlockVar;
import com.helger.jcodemodel.exceptions.JCodeModelException;
import com.helger.jcodemodel.writer.FormatterSettings;
import com.helger.jcodemodel.writer.settings.Wrap.ListWrapping.EListWrapStrategy;

@TestJCM
public class ForLoopTestGen {

  public static void addForMethod(JDefinedClass jdc) {
    // multiple blocks to avoid variables colliding
    {
      JMethod m = jdc.method(JMod.PUBLIC_STATIC_FINAL, jdc.owner().VOID, "initExpressions");
      JBlockVar vi = m.body().decl(jdc.owner().INT, "i");
      JForLoop _for = m.body()._for();
      for (int i = 0; i < 10; i++) {
        _for.init(vi, JExpr.lit(i));
      }
    }

    {
      JMethod m = jdc.method(JMod.PUBLIC_STATIC_FINAL, jdc.owner().VOID, "initVariables");
      JForLoop _for = m.body()._for();
      JBlockVar initV = _for.init(jdc.owner().INT, "init0", JExpr.lit(0));
      for (int i = 1; i < 10; i++) {
        initV.andVar("init" + i, i, JExpr._null());
      }
    }
  }

  protected static void addClassMethod(JPackage root, String className) throws JCodeModelException {
    addForMethod(root._class(className));
  }

  public void testWithDisabled(final JPackage root, FormatterSettings settings) throws JCodeModelException {
    settings.wrap.disable();
    addClassMethod(root, "DisabledWrap");
  }

  public void testWithDefaultOptions(final JPackage root) throws JCodeModelException {
    addClassMethod(root, "DefaultWrapOptions");
  }

  public void testWithWrapInitBinary(final JPackage root, FormatterSettings settings) throws JCodeModelException {
    settings.wrap.forLoop.init.condition(EListWrapStrategy.BINARY);
    addClassMethod(root, "WrapInitBinary");
  }

  public void testWithWrapInitRequired(final JPackage root, FormatterSettings settings) throws JCodeModelException {
    settings.wrap.forLoop.init.condition(EListWrapStrategy.REQUIRED);
    addClassMethod(root, "WrapInitRequired");
  }

}
