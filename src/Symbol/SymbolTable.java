package Symbol;

import Model.FieldModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SymbolTable {
    private final Map<String, SymbolNode> symbols = new HashMap<>();

    public void register(SymbolNode node){
        if(node != null && node.getId() != null){
            symbols.put(node.getId(), node);
        }
    }
    public SymbolNode find(String id) {
        if (id == null) return null;
        return this.symbols.get(id);
    }

    public boolean contains(String id) {
        if (id == null) return false;
        return this.symbols.containsKey(id);
    }

    public int size() {
        return this.symbols.size();
    }

    public void clear() {
        this.symbols.clear();
    }

    public Set<String> keySet() {
        return this.symbols.keySet();
    }

}
