package com.fiskmods.heroes;

import com.fiskmods.heroes.pack.exception.HeroPackMinVersionException;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Version {
   private static final Pattern PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)\\.(\\d+)(?:|-(?:alpha|rc)\\d+)$");
   private static final String SNAPSHOT = "^\\d{4}-\\d\\d-\\d\\d_\\d{4}$";
   public static final Version CURRENT = fromString("2.4.0");
   private final int maj;
   private final int min;
   private final int mmin;

   public Version(int maj, int min, int mmin) {
      this.maj = maj;
      this.min = min;
      this.mmin = mmin;
   }

   public static Version fromString(String s) {
      if (!s.matches("^\\d{4}-\\d\\d-\\d\\d_\\d{4}$") && !s.equals("${version}")) {
         Matcher m = PATTERN.matcher(s);
         if (!m.matches()) {
            throw new NumberFormatException(String.format("'%s' is not a valid version string", s));
         } else {
            int maj = Integer.parseInt(m.group(1));
            int min = Integer.parseInt(m.group(2));
            int mmin = Integer.parseInt(m.group(3));
            return new Version(maj, min, mmin);
         }
      } else {
         return new Version(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
      }
   }

   public void validate(String name, String minVersion) throws HeroPackMinVersionException {
      if (fromString(minVersion).isHigherThan(this)) {
         throw new HeroPackMinVersionException("Newer mod version required: " + minVersion + " (or higher)", name, minVersion);
      }
   }

   public boolean isHigherThan(Version v) {
      return this.maj == v.maj ? (this.min == v.min ? this.mmin > v.mmin : this.min > v.min) : this.maj > v.maj;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.maj, this.min, this.mmin);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof Version)) {
         return false;
      } else {
         Version other = (Version)obj;
         return this.maj == other.maj && this.min == other.min && this.mmin == other.mmin;
      }
   }

   @Override
   public String toString() {
      return this.maj + "." + this.min + "." + this.mmin;
   }
}
