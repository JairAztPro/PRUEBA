import pe.edu.utp.techlab.domain.CourseRules;
import java.math.BigDecimal;
public class RulesCheck {public static void main(String[] args){if(!CourseRules.normalizeName(" Java ").equals("Java"))throw new AssertionError();if(!CourseRules.validatePrice(new BigDecimal("12.3")).equals(new BigDecimal("12.30")))throw new AssertionError();try{CourseRules.validatePrice(new BigDecimal("-1"));throw new AssertionError();}catch(IllegalArgumentException expected){} System.out.println("3 comprobaciones Java correctas");}}
