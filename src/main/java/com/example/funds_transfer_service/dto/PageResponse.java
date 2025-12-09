package com.example.funds_transfer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
@Schema(description = "Generic response wrapper for pagination")
public class PageResponse<T> {

    @Schema(description = "Current page number", example = "0")
    int page;

    @Schema(description = "Page size", example = "10")
    int size;

    @Schema(description = "Total number of elements", example = "42")
    long totalElements;

    @Schema(description = "Total number of pages", example = "5")
    int totalPages;

    @Schema(description = "Flag for indicating the last page", example = "false")
    boolean last;

    @Schema(description = "Page content")
    List<T> content;
}
