package com.helger.jcodemodel.components.expressions;

import org.jspecify.annotations.NonNull;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.IJExpression;
import com.helger.jcodemodel.util.JCNameUtilities;

/// represents an annotation value (assigned to that annotation's use's attribute), referring to
/// a class
public class AnnotationValueFullClass implements IJExpression
{
  private final Class <?> m_aClass;

  public AnnotationValueFullClass (@NonNull final Class <?> aClass)
  {
    m_aClass = ValueEnforcer.notNull (aClass, "Class");
  }

  @Override
  public void generate (@NonNull final IJFormatter f)
  {
    f.print (JCNameUtilities.getFullName (m_aClass)).print (".class");
  }
}