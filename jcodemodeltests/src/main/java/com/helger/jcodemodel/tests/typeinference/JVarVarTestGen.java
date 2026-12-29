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
package com.helger.jcodemodel.tests.typeinference;

import com.helger.jcodemodel.compile.annotation.TestJCM;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.exceptions.JCodeModelException;

@TestJCM
public class JVarVarTestGen {

  public void VarTest(final JPackage root) throws JCodeModelException {
    var cl = root._class("VarTest");
    var jm = cl.method(JMod.PUBLIC, root.owner().VOID, "test");
    jm.body().decl(root.owner().INT, "baseInt").init(JExpr.lit(42));
    jm.body().decl(null, "testVar").init(JExpr.lit(42));
  }

}
