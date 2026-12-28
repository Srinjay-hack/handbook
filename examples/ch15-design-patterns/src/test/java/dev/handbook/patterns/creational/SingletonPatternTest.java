package dev.handbook.patterns.creational;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.LongStream;
class SingletonPatternTest {
 @Test void enumReferenceIsStable(){assertSame(SingletonPattern.Sequence.INSTANCE,SingletonPattern.Sequence.valueOf("INSTANCE"));}
 @Test void concurrentValuesAreUnique(){var values=LongStream.range(0,100).parallel().map(i->SingletonPattern.Sequence.INSTANCE.next()).distinct().count();assertEquals(100,values);}
}