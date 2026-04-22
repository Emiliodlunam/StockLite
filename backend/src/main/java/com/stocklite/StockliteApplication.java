package com.stocklite;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "StockLite API",
        version = "1.0",
        description = "Mini ERP de inventario — gestión de productos, movimientos y alertas de stock"
    )
)
public class StockliteApplication {
    public static void main(String[] args) {
        SpringApplication.run(StockliteApplication.class, args);
    }
}
