package dev.handbook.dsa.linkedlists;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.linkedlists.LinkedListsProblems.*;
class LinkedListsProblemsTest{
@Test void q335(){assertTrue(Arrays.equals(toArray(reverse(list(1,2,3))),new int[]{3,2,1}),"Reverse singly linked list");}
@Test void q336(){assertTrue(cycleCheck(),"Detect cycle Floyd");}
@Test void q337(){assertTrue(middle(list(1,2,3,4,5)).val==3 && middle(list(1,2,3,4)).val==3,"Middle node");}
@Test void q338(){assertTrue(Arrays.equals(toArray(merge(list(1,2,4),list(1,3,4))),new int[]{1,1,2,3,4,4}),"Merge two sorted lists");}
@Test void q339(){assertTrue(Arrays.equals(toArray(removeNth(list(1,2,3,4,5),2)),new int[]{1,2,3,5}),"Remove nth node from end");}
@Test void q340(){assertTrue(palindrome(list(1,2,2,1)) && !palindrome(list(1,2,3)),"Palindrome linked list");}
@Test void q341(){assertTrue(intersectionCheck(),"Intersection of linked lists");}
@Test void q342(){assertTrue(Arrays.equals(toArray(addNumbers(list(2,4,3),list(5,6,4))),new int[]{7,0,8}),"Add two numbers reversed digits");}
}
