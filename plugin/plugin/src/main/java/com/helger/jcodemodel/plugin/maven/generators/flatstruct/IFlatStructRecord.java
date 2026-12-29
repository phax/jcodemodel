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
package com.helger.jcodemodel.plugin.maven.generators.flatstruct;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import com.helger.jcodemodel.JCodeModel;
import com.helger.jcodemodel.components.AbstractJTypeUse;

public sealed interface IFlatStructRecord
{
  String localName ();

  /**
   * specify package-wide options
   * 
   * @param localName
   *        local name
   * @param options
   *        options
   */
  public record PackageCreation (String localName, FieldOptions options) implements IFlatStructRecord
  {}

  /**
   * create a class, with options
   * 
   * @param localName
   *        local name
   * @param parentType
   *        parent type
   * @param options
   *        options
   */
  public record ClassCreation (String localName, Encapsulated parentType, FieldOptions options) implements
                              IFlatStructRecord
  {}

  /**
   * create a field.
   */
  public sealed interface IFieldCreation extends IFlatStructRecord
  {
    String fieldName ();

    /**
     * @return fully readable requested type
     */
    String fieldClassName ();

    FieldOptions options ();
  }

  /**
   * A field definition in a class, with a simple type that can be an array
   * 
   * @param localName
   *        local name
   * @param fieldName
   *        field name
   * @param fieldType
   *        file type
   * @param options
   *        options
   */
  public record SimpleField (String localName, String fieldName, Encapsulated fieldType, FieldOptions options)
                            implements
                            IFieldCreation
  {
    @Override
    public String fieldClassName ()
    {
      return fieldType ().toString ();
    }
  }

  enum EEncapsulation
  {
    ARRAY ()
    {
      @Override
      public String apply (final String encapsulatedClassName)
      {
        return encapsulatedClassName + " []";
      }

      @Override
      public AbstractJTypeUse apply (final AbstractJTypeUse t, final JCodeModel cm)
      {
        return t.array ();
      }

      @Override
      public AbstractJTypeUse applyConcrete (final AbstractJTypeUse t, final JCodeModel cm, final ConcreteTypes concrete)
      {
        return t.array ();
      }
    },
    LIST ()
    {
      @Override
      public String apply (final String encapsulatedClassName)
      {
        return "List<" + encapsulatedClassName + ">";
      }

      @Override
      public AbstractJTypeUse apply (final AbstractJTypeUse e, final JCodeModel cm)
      {
        return cm.ref (List.class).narrow (e);
      }

      @Override
      public AbstractJTypeUse applyConcrete (final AbstractJTypeUse e, final JCodeModel cm, final ConcreteTypes concrete)
      {
        return cm.ref (concrete.list).narrow (e);
      }
    },
    MAP ()
    {
      @Override
      public String apply (final String encapsulatedClassName)
      {
        return "Map<Object, " + encapsulatedClassName + ">";
      }

      @Override
      public AbstractJTypeUse apply (final AbstractJTypeUse e, final JCodeModel cm)
      {
        return cm.ref (Map.class).narrow (cm.ref (Object.class)).narrow (e);
      }

      @Override
      public AbstractJTypeUse applyConcrete (final AbstractJTypeUse e, final JCodeModel cm, final ConcreteTypes concrete)
      {
        return cm.ref (concrete.map).narrow (cm.ref (Object.class)).narrow (e);
      }
    },
    SET ()
    {
      @Override
      public String apply (final String encapsulatedClassName)
      {
        return "Set<" + encapsulatedClassName + ">";
      }

      @Override
      public AbstractJTypeUse apply (final AbstractJTypeUse e, final JCodeModel cm)
      {
        return cm.ref (Set.class).narrow (e);
      }

      @Override
      public AbstractJTypeUse applyConcrete (final AbstractJTypeUse e, final JCodeModel cm, final ConcreteTypes concrete)
      {
        return cm.ref (concrete.set).narrow (e);
      }
    };

    public abstract String apply (String encapsulatedClassName);

    public abstract AbstractJTypeUse apply (AbstractJTypeUse e, JCodeModel cm);

    public abstract AbstractJTypeUse applyConcrete (AbstractJTypeUse e, JCodeModel cm, ConcreteTypes concrete);

    @Nullable
    public static EEncapsulation parse (@Nullable final String s)
    {
      if (s == null)
        return null;

      // remove internal whitespaces for eg arrays
      final String sReal = s.toLowerCase (Locale.ROOT).replaceAll ("\\s", "");
      return switch (sReal)
      {
        case "[]" -> ARRAY;
        case "list" -> LIST;
        case "map" -> MAP;
        case "set" -> SET;
        default -> throw new UnsupportedOperationException ();
      };
    }
  }

  record Encapsulated (String baseClassName, List <EEncapsulation> encapsulations)
  {
    private static final Pattern BASECLASS_PAT = Pattern.compile ("\\s*([\\w\\.]+)\\s*(.*)");
    private static final Pattern ENCAPS_PAT = Pattern.compile ("\\s*(\\[\\s*\\]|[\\w]+)\\s*(.*)");

    public static Encapsulated parse (final String s)
    {
      String baseClass = null;
      final ArrayList <EEncapsulation> encapsulations = new ArrayList <> ();
      if (s == null)
      {
        return new Encapsulated (baseClass, encapsulations);
      }
      final Matcher m = BASECLASS_PAT.matcher (s);
      if (m.matches ())
      {
        baseClass = m.group (1);
        String restType = m.group (2);
        while (restType != null && !restType.isBlank ())
        {
          final Matcher m2 = ENCAPS_PAT.matcher (restType);
          if (!m2.matches ())
          {
            break;
          }
          encapsulations.add (EEncapsulation.parse (m2.group (1)));
          restType = m2.group (2);
        }
      }
      return new Encapsulated (baseClass, encapsulations);
    }

    @Override
    public String toString ()
    {
      String ret = baseClassName ();
      for (final EEncapsulation enc : encapsulations ())
      {
        ret = enc.apply (ret);
      }
      return ret;
    }
  }
}
