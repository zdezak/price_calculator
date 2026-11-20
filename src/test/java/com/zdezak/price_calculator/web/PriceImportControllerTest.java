package com.zdezak.price_calculator.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.hamcrest.Matchers.containsString;

import com.zdezak.price_calculator.domain.exception.PriceImportException;
import com.zdezak.price_calculator.service.PriceImportService;
import com.zdezak.price_calculator.web.restcontroller.PriceImportController;

@WebMvcTest(PriceImportController.class)
public class PriceImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PriceImportService importService;

    @Test
    void shouldReturn400_whenFileIsEmpty() throws Exception {
        MockMultipartFile empty = new MockMultipartFile(
                "file", "price.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[0]);

        mockMvc.perform(multipart("/import").file(empty))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Файл пуст"));
    }

    @Test
    void shouldReturn200_whenImportSucceeds() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "price.xlsx", "application/octet-stream",
                "dummy-bytes".getBytes());

        mockMvc.perform(multipart("/import").file(file))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn400_whenImportFails() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "price.xlsx", "application/octet-stream",
                "dummy".getBytes());

        doThrow(new PriceImportException("Цвет не найден для пары: ..."))
                .when(importService).importFromExcel(any());

        mockMvc.perform(multipart("/import").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString("Цвет не найден")));
    }
}