package com.mercedesbenz.om.common.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GsonCloneFactoryImplTest {

  @Mock
  private Gson gson;

  private GsonCloneFactoryImpl gsonCloneFactory;

  @Test
  void should_deepClone_successfully() {
    // given
    gsonCloneFactory = new GsonCloneFactoryImpl(gson);
    TestObject original = TestObject.builder()
        .id(1L)
        .name("Test")
        .value(100)
        .build();
    String jsonString = "{\"id\":1,\"name\":\"Test\",\"value\":100}";
    TestObject cloned = TestObject.builder()
        .id(1L)
        .name("Test")
        .value(100)
        .build();

    when(gson.toJson(original)).thenReturn(jsonString);
    when(gson.fromJson(jsonString, TestObject.class)).thenReturn(cloned);

    // when
    TestObject result = gsonCloneFactory.deepClone(original, TestObject.class);

    // then
    assertNotNull(result);
    assertEquals(original.getId(), result.getId());
    assertEquals(original.getName(), result.getName());
    assertEquals(original.getValue(), result.getValue());
    verify(gson, times(1)).toJson(original);
    verify(gson, times(1)).fromJson(jsonString, TestObject.class);
  }

  @Test
  void should_deepClone_complexObject() {
    // given
    gsonCloneFactory = new GsonCloneFactoryImpl(gson);
    ComplexObject original = ComplexObject.builder()
        .id(1L)
        .name("Complex")
        .items(Arrays.asList("Item1", "Item2", "Item3"))
        .nested(NestedObject.builder()
            .nestedId(10)
            .nestedName("Nested")
            .build())
        .build();
    String jsonString = "{\"id\":1,\"name\":\"Complex\",\"items\":[\"Item1\",\"Item2\",\"Item3\"],\"nested\":{\"nestedId\":10,\"nestedName\":\"Nested\"}}";
    ComplexObject cloned = ComplexObject.builder()
        .id(1L)
        .name("Complex")
        .items(Arrays.asList("Item1", "Item2", "Item3"))
        .nested(NestedObject.builder()
            .nestedId(10)
            .nestedName("Nested")
            .build())
        .build();

    when(gson.toJson(original)).thenReturn(jsonString);
    when(gson.fromJson(jsonString, ComplexObject.class)).thenReturn(cloned);

    // when
    ComplexObject result = gsonCloneFactory.deepClone(original, ComplexObject.class);

    // then
    assertNotNull(result);
    assertEquals(original.getId(), result.getId());
    assertEquals(original.getName(), result.getName());
    assertEquals(original.getItems().size(), result.getItems().size());
    assertNotNull(result.getNested());
    assertEquals(original.getNested().getNestedId(), result.getNested().getNestedId());
    verify(gson, times(1)).toJson(original);
    verify(gson, times(1)).fromJson(jsonString, ComplexObject.class);
  }

  @Test
  void should_deepClone_withNullValues() {
    // given
    gsonCloneFactory = new GsonCloneFactoryImpl(gson);
    TestObject original = TestObject.builder()
        .id(1L)
        .name(null)
        .value(0)
        .build();
    String jsonString = "{\"id\":1,\"name\":null,\"value\":0}";
    TestObject cloned = TestObject.builder()
        .id(1L)
        .name(null)
        .value(0)
        .build();

    when(gson.toJson(original)).thenReturn(jsonString);
    when(gson.fromJson(jsonString, TestObject.class)).thenReturn(cloned);

    // when
    TestObject result = gsonCloneFactory.deepClone(original, TestObject.class);

    // then
    assertNotNull(result);
    assertEquals(original.getId(), result.getId());
    assertEquals(original.getName(), result.getName());
    verify(gson, times(1)).toJson(original);
    verify(gson, times(1)).fromJson(jsonString, TestObject.class);
  }

  @Test
  void should_deepClone_emptyObject() {
    // given
    gsonCloneFactory = new GsonCloneFactoryImpl(gson);
    TestObject original = TestObject.builder().build();
    String jsonString = "{}";
    TestObject cloned = TestObject.builder().build();

    when(gson.toJson(original)).thenReturn(jsonString);
    when(gson.fromJson(jsonString, TestObject.class)).thenReturn(cloned);

    // when
    TestObject result = gsonCloneFactory.deepClone(original, TestObject.class);

    // then
    assertNotNull(result);
    verify(gson, times(1)).toJson(original);
    verify(gson, times(1)).fromJson(jsonString, TestObject.class);
  }

  @Test
  void should_deepClone_differentInstances() {
    // given
    Gson realGson = new Gson();
    gsonCloneFactory = new GsonCloneFactoryImpl(realGson);
    TestObject original = TestObject.builder()
        .id(1L)
        .name("Test")
        .value(100)
        .build();

    // when
    TestObject result = gsonCloneFactory.deepClone(original, TestObject.class);

    // then
    assertNotNull(result);
    assertNotSame(original, result);
    assertEquals(original.getId(), result.getId());
    assertEquals(original.getName(), result.getName());
    assertEquals(original.getValue(), result.getValue());
  }

  @Test
  void should_deepClone_multipleInvocations() {
    // given
    gsonCloneFactory = new GsonCloneFactoryImpl(gson);
    TestObject original1 = TestObject.builder().id(1L).name("First").build();
    TestObject original2 = TestObject.builder().id(2L).name("Second").build();
    
    when(gson.toJson(original1)).thenReturn("{\"id\":1,\"name\":\"First\"}");
    when(gson.fromJson(anyString(), eq(TestObject.class)))
        .thenReturn(TestObject.builder().id(1L).name("First").build())
        .thenReturn(TestObject.builder().id(2L).name("Second").build());
    when(gson.toJson(original2)).thenReturn("{\"id\":2,\"name\":\"Second\"}");

    // when
    TestObject result1 = gsonCloneFactory.deepClone(original1, TestObject.class);
    TestObject result2 = gsonCloneFactory.deepClone(original2, TestObject.class);

    // then
    assertNotNull(result1);
    assertNotNull(result2);
    assertEquals(1L, result1.getId());
    assertEquals(2L, result2.getId());
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  static class TestObject {
    private Long id;
    private String name;
    private Integer value;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  static class ComplexObject {
    private Long id;
    private String name;
    private List<String> items;
    private NestedObject nested;
  }

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  static class NestedObject {
    private Integer nestedId;
    private String nestedName;
  }
}
