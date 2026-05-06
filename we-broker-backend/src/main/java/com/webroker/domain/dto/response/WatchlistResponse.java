package com.webroker.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class WatchlistResponse {
    private Long id;
    private List<WatchlistItemResponse> items;
}
