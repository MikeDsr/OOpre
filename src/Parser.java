public class Parser {
    private Lexer lexer;
    private GameSystem system;

    public Parser(Lexer lexer, GameSystem system) {
        this.lexer = lexer;
        this.system = system;
    }

    public void parseStructure() {
        parsePlayer(null);
    }

    private void parsePlayer(Player parent) {
        String name = lexer.peek();
        Player currentPlayer = system.findPlayer(name); 
        
        if (parent != null) {
            parent.addSubscriber(currentPlayer);
        }

        lexer.next();

        if ("(".equals(lexer.peek())) {
            lexer.next();
            
            parsePlayer(currentPlayer);
            
            while (",".equals(lexer.peek())) {
                lexer.next();
                parsePlayer(currentPlayer);
            }
            
            if (")".equals(lexer.peek())) {
                lexer.next();
            }
        }
    }
}
