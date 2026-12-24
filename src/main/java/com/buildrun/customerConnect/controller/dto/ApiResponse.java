package com.buildrun.customerConnect.controller.dto;

import java.util.List;

public record ApiResponse<T>(List<T> data, PaginationResponsne pagination) {
}
