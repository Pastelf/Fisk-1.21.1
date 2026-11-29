package com.fiskmods.heroes.pack.js;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JSArrowFuncConverter {
   private static final Pattern P_MULTI = Pattern.compile("(\\( *(?:|[\\w$]+? *(?:|, *(?:[\\w$]+? *, *)*?[\\w$]+?))\\)) *=>");
   private static final Pattern P_SINGLE = Pattern.compile("([\\w$]+?) *=>");

   public static String convert(String script) {
      script = process(script, P_MULTI, false);
      return process(script, P_SINGLE, true);
   }

   private static String process(String script, Pattern p, boolean flag) {
      if (script.contains("=>")) {
         Matcher m = p.matcher(script);
         if (m.find()) {
            int start = m.start();
            int end = m.end();
            int funcEnd = getFuncEnd(script, start, end);
            String s = script.substring(start, end);
            if (flag) {
               s = "function(" + script.substring(m.start(1), m.end(1)) + ")";
            } else {
               s = "function" + script.substring(m.start(1), m.end(1));
            }

            if (funcEnd > -1) {
               String s1 = script.substring(end, funcEnd).trim();
               if (!s1.contains("return")) {
                  s1 = "return " + s1;
               }

               script = script.substring(0, start) + s + "{" + s1 + "}" + script.substring(funcEnd, script.length());
               return process(script, p, flag);
            }

            script = script.substring(0, start) + s + script.substring(end, script.length());
            return process(script, p, flag);
         }
      }

      return script;
   }

   private static int getFuncEnd(String script, int start, int end) {
      if (script.substring(end).trim().startsWith("{")) {
         return -1;
      } else {
         int crvbr = 0;
         int sqbr = 0;
         int cbr = 0;
         int comma = 0;
         int strQ = 0;
         int strA = 0;
         int funcEnd = -1;

         for (int i = end; i < script.length(); i++) {
            char c = script.charAt(i);
            if (c == '"') {
               if (strA == 0 && script.charAt(i - 1) != '\\') {
                  strQ = strQ + 1 & 1;
               }
            } else if (c == '\'') {
               if (strQ == 0 && script.charAt(i - 1) != '\\') {
                  strA = strA + 1 & 1;
               }
            } else if (strQ == 0 && strA == 0) {
               if (c == ',') {
                  if (crvbr <= 0 && sqbr <= 0 && cbr <= 0) {
                     funcEnd = i;
                     break;
                  }
               } else if (c == '(') {
                  crvbr++;
               } else if (c == '[') {
                  sqbr++;
               } else if (c == '{') {
                  cbr++;
               } else if (c == ')') {
                  if (--crvbr < 0) {
                     funcEnd = i;
                     break;
                  }
               } else if (c == ']') {
                  if (--sqbr < 0) {
                     funcEnd = i;
                     break;
                  }
               } else if (c == '}') {
                  if (--cbr < 0) {
                     funcEnd = i;
                     break;
                  }
               }
            }
         }

         return funcEnd;
      }
   }
}
