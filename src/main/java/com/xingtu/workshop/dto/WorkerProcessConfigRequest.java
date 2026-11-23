package com.xingtu.workshop.dto;

import lombok.Data;

import java.util.List;

@Data
public class WorkerProcessConfigRequest {
    private List<Integer> processIds;
}
