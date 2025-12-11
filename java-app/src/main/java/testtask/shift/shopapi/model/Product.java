package testtask.shift.shopapi.model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@SuppressWarnings("PMD")
@MappedSuperclass
public abstract class Product implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    private String seriesNumber;

    private String producer;

    private BigDecimal price;

    private Long numberOfProductsInStock;

    public Product() {
    }

    public Product(Long id, String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock) {
        this.id = id;
        this.seriesNumber = seriesNumber;
        this.producer = producer;
        this.price = price;
        this.numberOfProductsInStock = numberOfProductsInStock;
    }

    public Product(String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock) {
        this.seriesNumber = seriesNumber;
        this.producer = producer;
        this.price = price;
        this.numberOfProductsInStock = numberOfProductsInStock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeriesNumber() {
        return seriesNumber;
    }

    public void setSeriesNumber(String seriesNumber) {
        this.seriesNumber = seriesNumber;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Long getNumberOfProductsInStock() {
        return numberOfProductsInStock;
    }

    public void setNumberOfProductsInStock(Long numberOfProductsInStock) {
        this.numberOfProductsInStock = numberOfProductsInStock;
    }
}
