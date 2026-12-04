package com.fiskmods.heroes.client.pack.json;

import com.google.gson.stream.JsonReader;
import java.io.IOException;

public interface JsonReaderFunc<T> {
   T read(JsonReader in) throws IOException;
}
