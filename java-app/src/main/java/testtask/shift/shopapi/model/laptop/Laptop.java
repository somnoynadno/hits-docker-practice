package testtask.shift.shopapi.model.laptop;

import testtask.shift.shopapi.model.Product;

import javax.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class Laptop extends Product {
    private LaptopSize size;

    public Laptop(Long id, String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock, LaptopSize size) {
        super(id, seriesNumber, producer, price, numberOfProductsInStock);
        this.size = size;
    }

    public Laptop(String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock, LaptopSize size) {
        super(seriesNumber, producer, price, numberOfProductsInStock);
        this.size = size;
    }

    public Laptop() {
    }

    public LaptopSize getSize() {
        return size;
    }

    public void setSize(LaptopSize size) {
        this.size = size;
    }
}
