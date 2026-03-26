package com.akash.ai_classroom.dto;

import com.akash.ai_classroom.entity.Role;
import lombok.Data;

@Data
public class MemberDTO {

    public Long id;

    public String name;

    public String email;

    public Role role;
}