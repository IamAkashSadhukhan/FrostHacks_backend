package com.akash.ai_classroom.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FAQResponse {

    private String question;
    private Long frequency;

}