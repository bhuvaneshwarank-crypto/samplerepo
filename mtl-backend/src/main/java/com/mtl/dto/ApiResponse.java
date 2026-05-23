package com.mtl.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class ApiResponse <T> {
        private Integer httpStatus;
        private String message;
        private T data;
}
