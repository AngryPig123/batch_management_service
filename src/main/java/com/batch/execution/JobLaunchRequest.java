package com.batch.execution;

import java.util.LinkedHashMap;
import java.util.Map;

public class JobLaunchRequest {

    private Map<String, String> params = new LinkedHashMap<>();

    public Map<String, String> getParams() {
        return params;
    }

    public void setParams(Map<String, String> params) {
        this.params = params;
    }
}
