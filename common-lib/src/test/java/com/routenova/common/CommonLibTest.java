package com.routenova.common;

import com.routenova.common.dto.PageResponse;
import com.routenova.common.exception.BusinessException;
import com.routenova.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommonLibTest {

    @Test
    void businessExceptionCarriesCodeAndStatus() {
        BusinessException ex = new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "missing");
        assertThat(ex.getCode()).isEqualTo("RESOURCE_NOT_FOUND");
        assertThat(ex.getStatus()).isEqualTo(404);
        assertThat(ex.getMessage()).isEqualTo("missing");
    }

    @Test
    void pageResponseHoldsValues() {
        PageResponse<String> page = new PageResponse<>(List.of("a"), 0, 20, 1, 1);
        assertThat(page.content()).containsExactly("a");
        assertThat(page.totalElements()).isEqualTo(1);
    }
}