import org.junit.Test;
import static org.junit.Assert.*;

public class ParserTest {
    @Test
    public void testParseSimple() {
        GameSystem gs = new GameSystem();
        gs.execute("add_player A 10 10 0 1");
        gs.execute("add_player B 10 10 0 1");
        
        Lexer lexer = new Lexer("A(B)");
        Parser parser = new Parser(lexer, gs);
        parser.parseStructure();
        
        assertTrue(gs.findPlayer("A").canHelp(gs.findPlayer("B")));
    }

    @Test
    public void testParseComplex() {
        GameSystem gs = new GameSystem();
        for (String name : new String[]{"A", "B", "C", "D"}) {
            gs.execute("add_player " + name + " 10 10 0 1");
        }
        
        Lexer lexer = new Lexer("A(B(D),C)");
        Parser parser = new Parser(lexer, gs);
        parser.parseStructure();
        
        Player a = gs.findPlayer("A");
        Player b = gs.findPlayer("B");
        Player c = gs.findPlayer("C");
        Player d = gs.findPlayer("D");
        
        assertTrue(a.canHelp(b));
        assertTrue(a.canHelp(c));
        assertTrue(a.canHelp(d));
        assertFalse(c.canHelp(d));
    }
}