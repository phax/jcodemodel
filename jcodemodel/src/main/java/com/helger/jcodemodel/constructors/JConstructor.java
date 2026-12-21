package com.helger.jcodemodel.constructors;

import java.util.Set;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.jcodemodel.IJFormatter;
import com.helger.jcodemodel.JBlock;
import com.helger.jcodemodel.JDefinedClass;
import com.helger.jcodemodel.JExpr;
import com.helger.jcodemodel.JInvocation;
import com.helger.jcodemodel.JMethod;

/// general constructor class, representing a constructor method in a [JDEfinedClass]
/// 
/// A constructor has, in addition to the same body a method has, a prologue that is itself a list of statements.
/// It also has an explicit call which is the sole source of this/super call.
/// 
/// constructor = (prologue) (explicitcall) (epilogue) ; (all 3 optional)
/// 
/// Note that in java VERSION<25 the prologue MUST be empty. Generating a source for VERSION<25 with non-empty prologue will fail at generation time.
public class JConstructor extends JMethod
{

  public JConstructor (int nMods, @NonNull JDefinedClass aClass)
  {
    super (nMods, aClass);
  }

  ///
  /// Prologue
  ///
  /// The prologue is a JBlock, but must be empty when java VERSION<25
  ///
  /// the statements it contains are executed while `this` is being constructed, therefore they
  /// should **never** contain
  /// - `this` reference
  /// - instance field read access
  /// - instance methods call or reference
  /// - super field or method access or reference.
  /// - nested instance class creation
  /// - `this(…)` or `super(…)` constructor call as those should only be in the dedicated field.
  ///

  @NonNull
  private JBlock prologue = new JBlock ();

  @NonNull
  public JBlock prologue ()
  {
    return prologue;
  }

  ///
  /// Explicit call management.
  ///
  /// The explicit call can be null, a `this(…)` or a `super(…)` invocation.
  ///
  /// Once set, it can't be set again without resetting it (to null) first. This is a protection
  /// against bugs.
  ///

  ///
  private static final Set <String> ALLOWED_EXPLICIT_METHODS = Set.of ("this", "super");

  /// present here to be overriden in sub classes
  protected Set <String> allowedExplicitMethods ()
  {
    return ALLOWED_EXPLICIT_METHODS;
  }

  /// the explicit call, when specified
  @Nullable
  private JInvocation explicitCall = null;

  @Nullable
  public JInvocation explicitCall ()
  {
    return explicitCall;
  }

  /// will throw an exception if the explicit call is already set (non null)
  /// @return the explicitCall, for chaining.
  @Nullable
  public JInvocation explicitCall (@Nullable JInvocation explicitCall)
  {
    if (explicitCall == null)
    {
      this.explicitCall = null;
      return null;
    }
    if (this.explicitCall != null)
    {
      throw new IllegalStateException ("explicit constructor call allready set to" +
                                       this.explicitCall +
                                       " ; reset it to null before setting it again");
    }
    if (explicitCall._methodName () == null || !allowedExplicitMethods ().contains (explicitCall._methodName ()))
    {
      throw new IllegalArgumentException ("can't add a constructor's explicit call to " +
                                          explicitCall._methodName () +
                                          " : only allowed are " +
                                          allowedExplicitMethods ());
    }
    this.explicitCall = explicitCall;
    return this.explicitCall;
  }

  /// set the explicit call to `this()` and return it. Fails if the explicit call is already set,
  /// even to a `this`.
  /// @return the new used `this()` call, for chaining (eg adding arguments)
  @NonNull
  public JInvocation callThis ()
  {
    return explicitCall (JExpr.invoke ("this"));
  }

  /// set the explicit call to `super()` and return it. Fails if the explicit call is already set,
  /// even to a `super`.
  /// @return the new used `super()` call, for chaining (eg adding arguments)
  @NonNull
  public JInvocation callSuper ()
  {
    return explicitCall (JExpr.invoke ("super"));
  }

  ///
  /// change to the JMethod source generation
  ///

  @Override
  protected boolean hasInstructions ()
  {
    return super.hasInstructions () || explicitCall != null || !prologue.isEmpty ();
  }

  /// instead of declaring the body, we create a new block that contains all the statement present,
  /// and declare it.
  @Override
  protected void declareInstructions (@NonNull IJFormatter f)
  {
    JBlock cpBlock = new JBlock ();
    if (!prologue.isEmpty ())
    {
      if (f.getJavaFeature () < 25)
      {
        throw new IllegalStateException ("constructor " +
                                         this +
                                         " declares a non-empy prologue, forbidden for java <25");
      }
      else
      {
        cpBlock.addAll (prologue.getContents ());
      }
    }
    if (explicitCall != null)
    {
      cpBlock.add (explicitCall);
    }
    cpBlock.addAll (body ().getContents ());
    f.statement (cpBlock);
  }

}
