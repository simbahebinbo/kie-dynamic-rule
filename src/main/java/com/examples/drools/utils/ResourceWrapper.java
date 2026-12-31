package com.examples.drools.utils;

import org.kie.api.io.Resource;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

@Data
@AllArgsConstructor
public class ResourceWrapper {

    @NonNull
    private Resource resource;

    @NonNull
    private String targetResourceName;
}
