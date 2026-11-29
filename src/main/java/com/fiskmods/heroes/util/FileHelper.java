package com.fiskmods.heroes.util;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.util.StringUtil;

public class FileHelper {
   public static String flatten(List<String> list) {
      String s = "";

      for (String s1 : list) {
         s = s + s1 + "\n";
      }

      return s;
   }

   public static String readLines(BufferedReader reader) throws IOException {
      StringBuilder out = new StringBuilder();

      String s;
      while ((s = reader.readLine()) != null) {
         out.append(s + "\n");
      }

      reader.close();
      return out.toString();
   }

   public static String compactifyJS(BufferedReader reader) throws IOException {
      StringBuilder out = new StringBuilder();

      String s;
      while ((s = reader.readLine()) != null) {
         s = s.replaceAll("^(?:\t| )+|(?:\t| )+$|(?:\t| )*\\/{2,}.*", "");
         if (!s.isEmpty()) {
            if (!s.matches(".+(;|,|\\{|:)") && !s.endsWith("}")) {
               s = s + "\n";
            }

            out.append(s);
         }
      }

      reader.close();
      return out.toString();
   }

   public static String stripComments(String line) {
      if (line.contains("//")) {
         boolean bal1 = false;
         boolean bal2 = false;

         for (int i = 0; i < line.length(); i++) {
            switch (line.charAt(i)) {
               case '"':
                  bal1 = bal2 ? bal1 : !bal1;
                  break;
               case '\'':
                  bal2 = bal1 ? bal2 : !bal2;
                  break;
               case '/':
                  if (!bal1 && !bal2 && i + 1 < line.length() && line.charAt(i + 1) == '/') {
                     line = line.substring(0, i);
                     return line;
                  }
            }
         }
      }

      return line;
   }

   public static byte[] compress(String s, Charset charset) throws IOException {
      if (StringUtil.isNullOrEmpty(s)) {
         return new byte[0];
      } else {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         GZIPOutputStream gzip = new GZIPOutputStream(out);
         gzip.write(s.getBytes(charset));
         gzip.close();
         return out.toByteArray();
      }
   }

   public static String decompress(byte[] bytes, Charset charset) throws IOException {
      GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(bytes));
      BufferedReader reader = new BufferedReader(new InputStreamReader(gzip, charset));
      StringBuilder out = new StringBuilder();

      String line;
      while ((line = reader.readLine()) != null) {
         out.append(line);
      }

      return out.toString();
   }

   public static void move(File from, File to) throws IOException {
      if (from.isDirectory()) {
         Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
      } else {
         com.google.common.io.Files.move(from, to);
      }
   }

   public static void returnFiles(File file, File from, File to) throws IOException {
      if ((file = new File(from, file.getName())).exists()) {
         move(file, new File(to, file.getName()));
      }
   }

   public static void deleteDirectory(File dir, FileFilter filter) throws IOException {
      File[] files = dir.listFiles(filter);
      if (files != null) {
         for (File file : files) {
            if (file.isDirectory()) {
               deleteDirectory(file, filter);
            } else {
               file.delete();
            }
         }
      }
   }
}
