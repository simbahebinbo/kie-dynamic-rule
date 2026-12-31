package com.examples.drools.fact;

import java.io.Serial;
import java.io.Serializable;

import lombok.Data;

@Data
public class Message implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String status;
}
