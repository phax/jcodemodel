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
package com.helger.jcodemodel.tests.switchexpression;

import com.helger.jcodemodel.*;
import com.helger.jcodemodel.compile.annotation.TestJCM;
import com.helger.jcodemodel.components.JEnumConstant;
import com.helger.jcodemodel.components.JMethod;
import com.helger.jcodemodel.components.JPackage;
import com.helger.jcodemodel.components.expressions.JExpr;
import com.helger.jcodemodel.components.expressions.JOp;
import com.helger.jcodemodel.components.expressionstatements.JSwitchExpression;
import com.helger.jcodemodel.components.expressionstatements.switchexpression.JCaseStatic;
import com.helger.jcodemodel.components.modifiers.JMod;
import com.helger.jcodemodel.components.types.JDefinedClass;
import com.helger.jcodemodel.components.variables.JVar;
import com.helger.jcodemodel.exceptions.JCodeModelException;

@TestJCM
public class SwitchExpressionTestGen
{

  public void basicSwitch (JPackage root, JCodeModel jcm) throws JCodeModelException
  {
    JDefinedClass cl = root._class ("BasicSwitch");
    JMethod m = cl.method (JMod.PUBLIC | JMod.STATIC, boolean.class, "isOdd");
    JVar i = m.param (jcm.INT, "i");
    JSwitchExpression sw = JExpr._switch (i);

    sw._case (JExpr.lit (0))._case (JExpr.lit (2)).yield (JExpr.FALSE);
    sw._case (JExpr.lit (1))._case (JExpr.lit (3)).yield (JExpr.TRUE);
    sw._case (JExpr.lit (4))
      ._case (JExpr.lit (5))
      ._case (JExpr.lit (6))
      ._case (JExpr.lit (7))
      ._case (JExpr.lit (8))
      ._case (JExpr.lit (9))
      .yield (JExpr.invoke (m).arg (JOp.minus (i, JExpr.lit (2))));
    JCaseStatic case10plus = sw._case (JExpr.lit (10))
                               .or (JExpr.lit (11))
                               .or (JExpr.lit (12))
                               .or (JExpr.lit (13))
                               .or (JExpr.lit (14))
                               .or (JExpr.lit (15))
                               .or (JExpr.lit (100))
                               .or (JExpr.lit (1000))
                               .or (JExpr.lit (10000))
                               .or (JExpr.lit (100000))
                               .or (JExpr.lit (1000000))
                               .or (JExpr.lit (10000000))
                               .or (JExpr.lit (100000000));
    case10plus.add (JExpr.assignMinus (i, JExpr.lit (10)));
    case10plus.yield (JExpr.invoke (m).arg (i));

    sw._default ()._throws (jcm, UnsupportedOperationException.class, JOp.plus (JExpr.lit ("case not handled : "), i));

    // java 17
    // return switch(o){ … };
    m.body ()._return (sw);
  }

  public void switchEnum (JPackage root, JCodeModel jcm) throws JCodeModelException
  {
    JDefinedClass cl = root._class ("ESwitch");
    JMethod m1 = cl.method (JMod.PUBLIC | JMod.STATIC, jcm.INT, "daysIn");
    JVar o = m1.param (jcm.ref (EnumMonths.class), "em");
    JSwitchExpression sw = JExpr._switch (o);
    m1.body ()._return (sw);
    sw._default ()
      // requires j21
      // .andNull()
      ._throws (jcm, UnsupportedOperationException.class);
    sw._case (jcm.ref (EnumMonths.JAN)).or (jcm.ref (EnumMonths.MAR)).yield (JExpr.lit (31));
    sw._case (jcm.ref (EnumMonths.FEB)).yield (JExpr.lit (28));

    JDefinedClass ep = root._enum ("EPeriod");
    JEnumConstant yearConstant = ep.enumConstant ("YEAR");
    JMethod m2 = cl.method (JMod.PUBLIC | JMod.STATIC, jcm.INT, "daysIn");
    o = m2.param (ep, "ep");
    sw = JExpr._switch (o);
    m2.body ()._return (sw);
    sw._case (yearConstant).yield (JExpr.lit (365));
    sw._case (ep.enumConstant ("WEEK")).yield (JExpr.lit (7));
    sw._case (ep.enumConstant ("MONTH"))
      ._throws (jcm, UnsupportedOperationException.class, JExpr.lit ("a month can have 28, 30 or 31 days."));
    sw._default ()._throws (jcm, UnsupportedOperationException.class);
  }

  /**
   * Throw a variable from an arrow case - the keyword and the variable must be separated by a
   * space.
   */
  public void throwVariable (JPackage root, JCodeModel jcm) throws JCodeModelException
  {
    JDefinedClass cl = root._class ("ThrowSwitch");
    JMethod m = cl.method (JMod.PUBLIC | JMod.STATIC, jcm.VOID, "check");
    JVar i = m.param (jcm.INT, "i");
    JVar e = m.param (jcm.ref (RuntimeException.class), "e");
    JSwitchExpression sw = JExpr._switch (i);
    m.body ().add (sw);
    sw._case (JExpr.lit (1)).getBlock ()._throw (e);
  }

}
