package testtask.shift.shopapi.model.pc;

import testtask.shift.shopapi.model.Product;

import javax.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class PersonalComputer extends Product {
    private FormFactor formFactor;

    public PersonalComputer() {
    }

    public PersonalComputer(String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock, FormFactor formFactor) {
        super(seriesNumber, producer, price, numberOfProductsInStock);
        this.formFactor = formFactor;
    }

    public PersonalComputer(Long id, String seriesNumber, String producer, BigDecimal price, Long numberOfProductsInStock, FormFactor formFactor) {
        super(id, seriesNumber, producer, price, numberOfProductsInStock);
        this.formFactor = formFactor;
    }

    public FormFactor getFormFactor() {
        return formFactor;
    }

    public void setFormFactor(FormFactor formFactor) {
        this.formFactor = formFactor;
    }
}
