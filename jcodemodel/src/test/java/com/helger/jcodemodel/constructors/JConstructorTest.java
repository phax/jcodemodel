package com.helger.jcodemodel.constructors;

import java.util.function.Function;

import org.junit.Assert;
import org.junit.Test;

import com.helger.base.io.nonblocking.NonBlockingStringWriter;
import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.JDefinedClass;
import com.helger.jcodemodel.JExpr;
import com.helger.jcodemodel.JMod;
import com.helger.jcodemodel.exceptions.JCodeModelException;
import com.helger.jcodemodel.util.CodeModelTestsHelper;
import com.helger.jcodemodel.writer.JFormatter;

public class JConstructorTest
{

  private static Function <NonBlockingStringWriter, JFormatter> CREATOR_J17 = CodeModelTestsHelper.creator (17);
  private static Function <NonBlockingStringWriter, JFormatter> CREATOR_J25 = CodeModelTestsHelper.creator (25);

  @Test
  public void testExplicitThisBody () throws JCodeModelException
  {
    JCodeModel jcm = new JCodeModel ();
    JDefinedClass jcl = jcm._class ("Test");
    JConstructor cs = jcl.constructor (JMod.PUBLIC);
    cs.body ().assign (JExpr.ref ("a"), JExpr.lit (0));
    cs.callThis ().arg ("abc");
    Assert.assertEquals ("""
        public Test() {
            this("abc");
            a = 0;
        }
        """, CodeModelTestsHelper.toString (cs, CREATOR_J17));
    Assert.assertEquals ("""
        public Test() {
            this("abc");
            a = 0;
        }
        """, CodeModelTestsHelper.toString (cs, CREATOR_J25));
    Assert.assertThrows (IllegalStateException.class, () -> cs.callThis ());
    Assert.assertThrows (IllegalStateException.class, () -> cs.callSuper ());
  }

  @Test
  public void testExplicitSuperBody () throws JCodeModelException
  {
    JCodeModel jcm = new JCodeModel ();
    JDefinedClass jcl = jcm._class ("Test");
    JConstructor cs = jcl.constructor (JMod.PUBLIC);
    cs.body ().assign (JExpr.ref ("b"), JExpr.lit ('b'));
    cs.callSuper ().arg ('v');
    Assert.assertEquals ("""
        public Test() {
            super('v');
            b = 'b';
        }
        """, CodeModelTestsHelper.toString (cs, CREATOR_J17));
    Assert.assertEquals ("""
        public Test() {
            super('v');
            b = 'b';
        }
        """, CodeModelTestsHelper.toString (cs, CREATOR_J25));
    Assert.assertThrows (IllegalStateException.class, () -> cs.callThis ());
    Assert.assertThrows (IllegalStateException.class, () -> cs.callSuper ());
  }


}
