import org.junit.Test;
import static org.junit.Assert.*;

public class LexerTest {

    @Test
    public void testNormalTokens() {
        Lexer lexer = new Lexer("A(B,C)");
        assertEquals("A", lexer.peek());
        lexer.next();
        assertEquals("(", lexer.peek());
        lexer.next();
        assertEquals("B", lexer.peek());
        lexer.next();
        assertEquals(",", lexer.peek());
        lexer.next();
        assertEquals("C", lexer.peek());
        lexer.next();
        assertEquals(")", lexer.peek());
        lexer.next();
        assertNull(lexer.peek()); // 读完了应该是 null
    }

    @Test
    public void testWhitespaceRemoved() {
        Lexer lexer = new Lexer("  A  (  B ) ");
        assertEquals("A", lexer.peek());
        lexer.next();
        assertEquals("(", lexer.peek());
    }

    @Test(expected = RuntimeException.class)
    public void testUnexpectedCharacter() {
        new Lexer("#AB"); 
    }
}