package com.helger.jcodemodel.constructors;

import java.util.Set;

import org.jspecify.annotations.NonNull;

import com.helger.jcodemodel.JDefinedClass;

/// a enum constructor can't call super 
public class JEnumConstructor extends JConstructor
{

  public JEnumConstructor (int nMods, @NonNull JDefinedClass aClass)
  {
    super (nMods, aClass);
  }

  private static final Set <String> ALLOWED_EXPLICIT_METHODS = Set.of ("this");

  protected Set <String> allowedExplicitMethods ()
  {
    return ALLOWED_EXPLICIT_METHODS;
  }

}
