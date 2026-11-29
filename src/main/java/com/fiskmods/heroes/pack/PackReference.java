package com.fiskmods.heroes.pack;

import java.util.Comparator;
import java.util.Objects;

public class PackReference {
   public static final Comparator<PackReference> COMPARE_MARKETPLACE = Comparator.comparing(t -> t.marketplace);
   public static final Comparator<PackReference> COMPARE_DOMAIN = Comparator.comparing(t -> t.domain);
   public final String fileName;
   public final String domain;
   public final String name;
   public final String watermark;
   public final boolean marketplace;
   public final boolean hidden;
   int pageNum;

   public PackReference(String fileName, String domain, String name, String watermark, boolean marketplace, boolean hidden) {
      this.fileName = fileName;
      this.domain = domain;
      this.name = name;
      this.watermark = watermark != null ? watermark.replaceAll("(?i)&([0-9A-FK-OR])", "§$1") : null;
      this.marketplace = marketplace;
      this.hidden = hidden;
   }

   public PackReference(HeroPack pack) {
      this(pack.getFileName(), pack.getDomain(), pack.getName(), pack.getWatermark(), pack.isMarketplace(), pack.isHidden());
   }

   public int getPageNumber() {
      return this.pageNum;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.domain);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (!(obj instanceof PackReference)) {
         return false;
      } else {
         PackReference other = (PackReference)obj;
         return Objects.equals(this.domain, other.domain);
      }
   }

   @Override
   public String toString() {
      return "PackReference[domain="
         + this.domain
         + ", name="
         + this.name
         + ", watermark="
         + this.watermark
         + ", marketplace="
         + this.marketplace
         + ", hidden="
         + this.hidden
         + "]";
   }

   public static class Filter {
      private final PackReference[] array;
      private int index;

      public Filter(PackReference[] array) {
         this.array = array;
      }

      public int getIndex() {
         return this.index;
      }

      public PackReference cycle(int amount) {
         this.index += amount;

         while (this.index < 0) {
            this.index = this.index + this.array.length;
         }

         while (this.index >= this.array.length) {
            this.index = this.index - this.array.length;
         }

         return this.array[this.index];
      }

      public PackReference get() {
         return this.index >= 0 && this.index < this.array.length ? this.array[this.index] : null;
      }
   }
}
