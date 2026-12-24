package com.helger.jcodemodel.components.expressions;

import org.jspecify.annotations.NonNull;

import com.helger.base.enforce.ValueEnforcer;
import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.components.AbstractJAnnotationValueOwned;
import com.helger.jcodemodel.components.IJExpression;

public class JEnumConstantExpr implements IJExpression
{
  /**
   * 
   */
  private final AbstractJAnnotationValueOwned abstractJAnnotationValueOwned;
  private final Enum <?> m_aEnumConstant;

  public JEnumConstantExpr (AbstractJAnnotationValueOwned abstractJAnnotationValueOwned,
                            @NonNull final Enum <?> aEnumConstant)
  {
    this.abstractJAnnotationValueOwned = abstractJAnnotationValueOwned;
    m_aEnumConstant = ValueEnforcer.notNull (aEnumConstant, "EnumConstant");
  }

  @Override
  public void generate (@NonNull final IJFormatter f)
  {
    f.type (this.abstractJAnnotationValueOwned.owner ().ref (m_aEnumConstant.getDeclaringClass ())).print ('.').print (m_aEnumConstant.name ());
  }

  public Enum <?> getEnumConstant ()
  {
    return m_aEnumConstant;
  }
}