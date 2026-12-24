package com.buildrun.customerConnect.controller.dto;

import jakarta.persistence.criteria.CriteriaBuilder;

public record PaginationResponsne(Integer page,
                                  Integer pageSize,
                                  Long totalElements,
                                  Integer totalPage) {
}
