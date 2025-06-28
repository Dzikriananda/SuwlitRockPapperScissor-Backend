package com.dzikriananda.suwlitrockpaperscissors.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL) // Excludes null fields from response
public class ResponseClass<T> {
    T data;
    String message;
    String status;

    public ResponseClass(@Nullable T obj,String status,String message) {
        this.data = obj;
        this.status = status;
        this.message = message;
    }
}
