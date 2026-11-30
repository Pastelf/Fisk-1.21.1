package com.fiskmods.heroes.client.pack.json.hero;

/**
 * STUB(port): só o format. O resto (caminhos com variáveis "&lt;nome&gt;" das texturas compostas .tx.json, ResourceVarTx)
 * entra junto com as texturas compostas.
 */
public class TexturePath {
   public static String format(String s, String textureDir) {
      int i = s.indexOf(':');
      return i >= 0 ? s.substring(0, i + 1) + textureDir + s.substring(i + 1) + ".png" : textureDir + s + ".png";
   }
}
