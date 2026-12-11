package edu.connectx;

import java.util.*;

/** Small JSON codec so the TCP protocol stays dependency-light. */
final class Json {
    private Json() { }
    static String write(Object v) {
        if (v == null) return "null";
        if (v instanceof String s) return quote(s);
        if (v instanceof Number || v instanceof Boolean) return v.toString();
        if (v instanceof Map<?, ?> m) { StringJoiner j = new StringJoiner(",", "{", "}"); m.forEach((k,x)->j.add(quote(String.valueOf(k))+":"+write(x))); return j.toString(); }
        if (v instanceof Iterable<?> a) { StringJoiner j = new StringJoiner(",", "[", "]"); a.forEach(x->j.add(write(x))); return j.toString(); }
        return quote(String.valueOf(v));
    }
    private static String quote(String s) { StringBuilder b=new StringBuilder("\""); for(char c:s.toCharArray()) { switch(c) { case '"'->b.append("\\\""); case '\\'->b.append("\\\\"); case '\n'->b.append("\\n"); case '\r'->b.append("\\r"); case '\t'->b.append("\\t"); default->{ if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c); } } } return b.append('"').toString(); }
    static Map<String,Object> read(String s) { Parser p=new Parser(s); Object v=p.value(); if(!(v instanceof Map<?,?> m))throw new IllegalArgumentException("Expected JSON object"); Map<String,Object> out=new LinkedHashMap<>(); m.forEach((k,x)->out.put(String.valueOf(k),x)); return out; }
    private static final class Parser {
        final String s; int i; Parser(String s){this.s=s;}
        void ws(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}
        Object value(){ws(); if(i>=s.length())throw err(); char c=s.charAt(i); if(c=='"')return str(); if(c=='{')return obj(); if(c=='[')return arr(); if(s.startsWith("true",i)){i+=4;return true;} if(s.startsWith("false",i)){i+=5;return false;} if(s.startsWith("null",i)){i+=4;return null;} int a=i; if(c=='-')i++; while(i<s.length()&&(Character.isDigit(s.charAt(i))||".eE+-".indexOf(s.charAt(i))>=0))i++; if(a==i)throw err(); String n=s.substring(a,i); try{return n.contains(".")||n.contains("e")||n.contains("E")?Double.parseDouble(n):Long.parseLong(n);}catch(Exception e){throw err();} }
        Map<String,Object> obj(){i++;Map<String,Object> m=new LinkedHashMap<>();ws();if(take('}'))return m;do{ws();String k=str();ws();need(':');m.put(k,value());ws();if(take('}'))return m;need(',');}while(true);}
        List<Object> arr(){i++;List<Object>a=new ArrayList<>();ws();if(take(']'))return a;do{a.add(value());ws();if(take(']'))return a;need(',');}while(true);}
        String str(){need('"');StringBuilder b=new StringBuilder();while(i<s.length()){char c=s.charAt(i++);if(c=='"')return b.toString();if(c=='\\'){if(i>=s.length())throw err();char e=s.charAt(i++);switch(e){case '"','\\','/'->b.append(e);case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'b'->b.append('\b');case 'f'->b.append('\f');case 'u'->{if(i+4>s.length())throw err();b.append((char)Integer.parseInt(s.substring(i,i+4),16));i+=4;}default->throw err();}}else b.append(c);}throw err();}
        boolean take(char c){if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}void need(char c){ws();if(!take(c))throw err();}IllegalArgumentException err(){return new IllegalArgumentException("Malformed JSON near offset "+i);}
    }
}
