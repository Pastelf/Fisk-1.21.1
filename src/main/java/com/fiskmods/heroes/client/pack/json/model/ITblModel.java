package com.fiskmods.heroes.client.pack.json.model;

public interface ITblModel {
   TblModelBase create();

   ITblModel copy();

   ITblModel inverted();

   ITblModel inflated(float amount);
}
