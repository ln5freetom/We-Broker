package com.webroker.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class WatchlistItemResponse {
    private Long id;
    private String symbol;
    private Instant addedAt;
}
