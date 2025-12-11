package testtask.shift.shopapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import testtask.shift.shopapi.model.laptop.Laptop;
import testtask.shift.shopapi.model.laptop.LaptopSize;
import testtask.shift.shopapi.repository.LaptopRepository;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaptopServiceImplTest {

    @Mock
    private LaptopRepository laptopRepository;

    @InjectMocks
    private LaptopServiceImpl laptopService;

    private Laptop testLaptop;

    @BeforeEach
    void setUp() {
        testLaptop = new Laptop();
        testLaptop.setId(1L);
        testLaptop.setSeriesNumber("SN001");
        testLaptop.setProducer("Dell");
        testLaptop.setPrice(BigDecimal.valueOf(999.99));
        testLaptop.setNumberOfProductsInStock(10L);
        testLaptop.setSize(LaptopSize.Inch13);
    }

    @Test
    void testGetAllLaptops_ShouldReturnAllLaptops() {
        // Arrange
        Laptop laptop2 = createTestLaptop(2L, "SN002", "HP", BigDecimal.valueOf(1299.99), 5L, LaptopSize.Inch15);
        List<Laptop> laptops = Arrays.asList(testLaptop, laptop2);

        when(laptopRepository.findAll()).thenReturn(laptops);

        // Act
        Iterable<Laptop> result = laptopService.getAllLaptops();

        // Assert
        assertNotNull(result);
        assertEquals(2, ((List<Laptop>) result).size());
        verify(laptopRepository, times(1)).findAll();
    }

    @Test
    void testGetLaptop_WhenExists_ShouldReturnLaptop() {
        // Arrange
        Long id = 1L;
        when(laptopRepository.findById(id)).thenReturn(Optional.of(testLaptop));

        // Act
        Laptop result = laptopService.getLaptop(id);

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("SN001", result.getSeriesNumber());
        verify(laptopRepository, times(1)).findById(id);
    }

    @Test
    void testGetLaptop_WhenNotExists_ShouldThrowException() {
        // Arrange
        Long id = 999L;
        when(laptopRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> laptopService.getLaptop(id));
        verify(laptopRepository, times(1)).findById(id);
    }

    @Test
    void testSave_ShouldReturnSavedLaptop() {
        // Arrange
        Laptop newLaptop = createTestLaptop(null, "SN003", "Lenovo", BigDecimal.valueOf(799.99), 8L, LaptopSize.Inch14);
        Laptop savedLaptop = createTestLaptop(3L, "SN003", "Lenovo", BigDecimal.valueOf(799.99), 8L, LaptopSize.Inch14);

        when(laptopRepository.save(any(Laptop.class))).thenReturn(savedLaptop);

        // Act
        Laptop result = laptopService.save(newLaptop);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("SN003", result.getSeriesNumber());
        verify(laptopRepository, times(1)).save(any(Laptop.class));
    }

    @Test
    void testSave_WhenUpdatingExisting_ShouldReturnUpdatedLaptop() {
        // Arrange
        testLaptop.setPrice(BigDecimal.valueOf(1099.99));
        when(laptopRepository.save(any(Laptop.class))).thenReturn(testLaptop);

        // Act
        Laptop result = laptopService.save(testLaptop);

        // Assert
        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(1099.99), result.getPrice());
        verify(laptopRepository, times(1)).save(testLaptop);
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

