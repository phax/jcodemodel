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
package com.helger.jcodemodel.tests.instanceofvar;

import java.util.Collection;
import java.util.Map;

import com.helger.jcodemodel.compile.annotation.TestJCM;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.exceptions.JCodeModelException;

@TestJCM
public class InstanceOfVarTestGen {

  public void instanceOfVarGen(final JPackage root) throws JCodeModelException {
    var cl = root._class("ExampleInstanceOfVar");
    var jm = cl.method(JMod.PUBLIC | JMod.STATIC, root.owner().INT, "toInt");
    var param = jm.param(Object.class, "o");

    jm.body()._if(param.eqNull())._then()._return(JExpr.lit(0));

    // string : strip.length
    var instanceOf = JExpr.instanceOf(param, root.owner().ref(String.class), "s");
    jm.body()._if(instanceOf.cand(instanceOf.var().invoke("isBlank").not()))
        ._then()._return(instanceOf.var().invoke("strip").invoke("length"));

    // collection : size
    instanceOf = JExpr.instanceOf(param, root.owner().ref(Collection.class), "c");
    jm.body()._if(instanceOf)
        ._then()._return(instanceOf.var().invoke("size"));

    // Map : size
    instanceOf = JExpr.instanceOf(param, root.owner().ref(Map.class), "m");
    jm.body()._if(instanceOf)
        ._then()._return(instanceOf.var().invoke("size"));

    // Number : intValue
    instanceOf = JExpr.instanceOf(param, root.owner().ref(Number.class), "n");
    jm.body()._if(instanceOf)
        ._then()._return(instanceOf.var().invoke("intValue"));

    jm.body()._return(JExpr.lit(0));
  }

}
