package com.codewalnut.catalog.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

class PagedResponseTest {

    @ParameterizedTest(name = "total={0}, size={1} -> {2} pages")
    @CsvSource({"0,20,0", "1,20,1", "3,2,2", "4,2,2", "20,20,1", "21,20,2", "50007,100,501"})
    void totalPagesIsCeilingOfTotalOverSize(long total, int size, int expectedPages) {
        List<String> content = total == 0 ? List.of() : List.of("x");

        PagedResponse<String> response = PagedResponse.<String, String>from(new PageImpl<>(content, PageRequest.of(0, size), total), s -> s);

        assertThat(response.total()).isEqualTo(total);
        assertThat(response.totalPages()).isEqualTo(expectedPages);
    }

    @Test
    void pageBeyondLastKeepsRealTotal() {
        PagedResponse<String> response = PagedResponse.<String, String>from(new PageImpl<>(List.of(), PageRequest.of(2, 2), 3), s -> s);

        assertThat(response.items()).isEmpty();
        assertThat(response.page()).isEqualTo(2);
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.total()).isEqualTo(3);
        assertThat(response.totalPages()).isEqualTo(2);
    }

    @Test
    void mapsEveryItem() {
        PagedResponse<Integer> response =
                PagedResponse.from(new PageImpl<>(List.of("a", "bb"), PageRequest.of(0, 20), 2), String::length);

        assertThat(response.items()).containsExactly(1, 2);
    }
}
