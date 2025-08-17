package com.llizzard.apiproblems;


import org.springframework.http.HttpStatus;

public interface ErrorCode {
    String code();
    String title();
    HttpStatus status();
}
