package com.shopkart.backend.common.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {

    private List<T> content; // The actual data for this page
    private int pageNumber; // Current page (0-indexed)
    private int pageSize; // How many items per page
    private long totalElements; // Total records in the database
    private int totalPages; // Total number of pages
    private boolean last; // Is this the last page?
}
