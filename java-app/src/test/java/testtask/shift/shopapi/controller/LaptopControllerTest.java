package testtask.shift.shopapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import testtask.shift.shopapi.model.laptop.Laptop;
import testtask.shift.shopapi.model.laptop.LaptopSize;
import testtask.shift.shopapi.service.LaptopService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LaptopControllerTest {

    @Mock
    private LaptopService laptopService;

    @InjectMocks
    private LaptopController laptopController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(laptopController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetLaptops_ShouldReturnList() throws Exception {
        // Arrange
        Laptop laptop1 = createTestLaptop(1L, "SN001", "Dell", BigDecimal.valueOf(999.99), 10L, LaptopSize.Inch13);
        Laptop laptop2 = createTestLaptop(2L, "SN002", "HP", BigDecimal.valueOf(1299.99), 5L, LaptopSize.Inch15);
        List<Laptop> laptops = Arrays.asList(laptop1, laptop2);

        when(laptopService.getAllLaptops()).thenReturn(laptops);

        // Act & Assert
        mockMvc.perform(get("/api/laptops"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].seriesNumber").value("SN001"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].seriesNumber").value("SN002"));

        verify(laptopService, times(1)).getAllLaptops();
    }

    @Test
    void testGetLaptop_WhenExists_ShouldReturnLaptop() throws Exception {
        // Arrange
        Long id = 1L;
        Laptop laptop = createTestLaptop(id, "SN001", "Dell", BigDecimal.valueOf(999.99), 10L, LaptopSize.Inch13);

        when(laptopService.getLaptop(id)).thenReturn(laptop);

        // Act & Assert
        mockMvc.perform(get("/api/laptops/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.seriesNumber").value("SN001"))
                .andExpect(jsonPath("$.producer").value("Dell"))
                .andExpect(jsonPath("$.price").value(999.99))
                .andExpect(jsonPath("$.size").value("13 inches"));

        verify(laptopService, times(1)).getLaptop(id);
    }

    @Test
    void testCreateLaptop_ShouldReturnCreatedLaptop() throws Exception {
        // Arrange
        Laptop inputLaptop = createTestLaptop(null, "SN003", "Lenovo", BigDecimal.valueOf(799.99), 8L, LaptopSize.Inch14);
        Laptop savedLaptop = createTestLaptop(3L, "SN003", "Lenovo", BigDecimal.valueOf(799.99), 8L, LaptopSize.Inch14);

        when(laptopService.save(any(Laptop.class))).thenReturn(savedLaptop);

        // Act & Assert
        mockMvc.perform(post("/api/laptops/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputLaptop)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.seriesNumber").value("SN003"))
                .andExpect(jsonPath("$.producer").value("Lenovo"));

        verify(laptopService, times(1)).save(any(Laptop.class));
    }

    @Test
    void testEditLaptop_WhenExists_ShouldReturnUpdatedLaptop() throws Exception {
        // Arrange
        Long id = 1L;
        Laptop existingLaptop = createTestLaptop(id, "SN001", "Dell", BigDecimal.valueOf(999.99), 10L, LaptopSize.Inch13);
        Laptop updatedLaptop = createTestLaptop(id, "SN001-UPDATED", "Dell", BigDecimal.valueOf(1099.99), 15L, LaptopSize.Inch15);

        when(laptopService.getLaptop(id)).thenReturn(existingLaptop);
        when(laptopService.save(any(Laptop.class))).thenReturn(updatedLaptop);

        // Act & Assert
        mockMvc.perform(put("/api/laptops/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedLaptop)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.seriesNumber").value("SN001-UPDATED"))
                .andExpect(jsonPath("$.price").value(1099.99));

        verify(laptopService, times(1)).getLaptop(id);
        verify(laptopService, times(1)).save(any(Laptop.class));
    }

    @Test
    void testGetLaptop_WhenNotExists_ShouldThrowException() throws Exception {
        // Arrange
        Long id = 999L;
        when(laptopService.getLaptop(id)).thenThrow(new org.springframework.data.rest.webmvc.ResourceNotFoundException("Laptop not found"));

        // Act & Assert
        mockMvc.perform(get("/api/laptops/{id}", id))
                .andExpect(status().isNotFound());

        verify(laptopService, times(1)).getLaptop(id);
    }

    private Laptop createTestLaptop(Long id, String seriesNumber, String producer, BigDecimal price, Long stock, LaptopSize size) {
        Laptop laptop = new Laptop();
        if (id != null) {
            laptop.setId(id);
        }
        laptop.setSeriesNumber(seriesNumber);
        laptop.setProducer(producer);
        laptop.setPrice(price);
        laptop.setNumberOfProductsInStock(stock);
        laptop.setSize(size);
        return laptop;
    }
}

