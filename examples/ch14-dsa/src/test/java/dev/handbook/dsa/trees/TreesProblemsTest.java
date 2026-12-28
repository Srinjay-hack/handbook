package dev.handbook.dsa.trees;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.trees.TreesProblems.*;
class TreesProblemsTest{
@Test void q343(){assertTrue(maxDepth(tree()).equals(3),"Binary tree maximum depth");}
@Test void q344(){assertTrue(inorder(tree()).equals(List.of(9,3,15,20,7)),"Inorder traversal iterative");}
@Test void q345(){assertTrue(levels(tree()).equals(List.of(List.of(3),List.of(9,20),List.of(15,7))),"Binary tree level order");}
@Test void q346(){assertTrue(validBst(bst()) && !validBst(tree()),"Validate BST range");}
@Test void q347(){assertTrue(lcaBst(bst(),2,8).val==6,"Lowest common ancestor BST");}
@Test void q348(){assertTrue(diameter(tree())==3,"Diameter of binary tree");}
@Test void q349(){assertTrue(invertedCheck(),"Invert binary tree");}
@Test void q350(){assertTrue(pathSum(tree(),30) && !pathSum(tree(),100),"Path sum root-to-leaf");}
}
