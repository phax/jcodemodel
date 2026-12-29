
/// A switch expression is a switch statement that can be used as an expression.
/// 
/// Contrary to the switch statement, it can't accept `break` instructions, but does accept `yield`
/// 
/// Instead of using one `case` instruction per allowed label, they are enumerated using commas
/// ```java
/// case 1,2,3 -> 4
/// ```
/// 
package com.helger.jcodemodel.components.expressionstatements.switchexpression;
