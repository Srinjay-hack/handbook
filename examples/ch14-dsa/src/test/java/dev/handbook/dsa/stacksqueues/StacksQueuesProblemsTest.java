package dev.handbook.dsa.stacksqueues;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.stacksqueues.StacksQueuesProblems.*;
class StacksQueuesProblemsTest{
@Test void q327(){assertTrue(validBrackets("([]{})") && !validBrackets("([)]"),"Valid parentheses");}
@Test void q328(){assertTrue(Arrays.equals(nextGreater(new int[]{2,1,2,4,3}),new int[]{4,2,4,-1,-1}),"Next greater element to right");}
@Test void q329(){assertTrue(Arrays.equals(dailyTemperatures(new int[]{73,74,75,71,69,72,76,73}),new int[]{1,1,4,2,1,1,0,0}),"Daily temperatures");}
@Test void q330(){assertTrue(evalRpn(new String[]{"2","1","+","3","*"})==9,"Evaluate reverse Polish notation");}
@Test void q331(){assertTrue(largestRectangle(new int[]{2,1,5,6,2,3})==10,"Largest rectangle histogram");}
@Test void q332(){assertTrue(minStackCheck(),"Min stack");}
@Test void q333(){assertTrue(queueCheck(),"Queue using two stacks");}
@Test void q334(){assertTrue(Arrays.equals(windowMax(new int[]{1,3,-1,-3,5,3,6,7},3),new int[]{3,3,5,5,6,7}),"Sliding window maximum");}
}
