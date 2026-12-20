package com.budiluhur.spring.catalog.api;

import com.budiluhur.spring.catalog.api.model.Product;
import com.budiluhur.spring.catalog.api.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	public CommandLineRunner seedData(ProductRepository productRepository) {
		return args -> {
			if (productRepository.count() == 0) {
				String[] products = {
					"Keyboard Mekanik RGB|450000",
					"Mouse Gaming Wireless|250000",
					"Monitor 27 inch 144Hz|2500000",
					"Headset Stereo Pro|750000",
					"Webcam 1080p Full HD|500000",
					"USB Hub 7 Port|150000",
					"Mousepad XXL|200000",
					"Keyboard Wireless Compact|300000",
					"Stand Monitor Adjustable|400000",
					"Cooling Pad Laptop|350000",
					"HDMI Cable Premium|120000",
					"Power Bank 20000mAh|350000",
					"USB Type-C Hub|400000",
					"Laptop Stand Ergonomic|450000",
					"Screen Protector Tempered|80000",
					"Keyboard Case Protective|150000",
					"Mouse Pad Wireless Charging|280000",
					"External SSD 1TB|1200000",
					"USB Adapter Multi Port|180000",
					"Desk Lamp LED Adjustable|250000",
					"Cable Organizer Kit|50000",
					"Phone Stand Desktop|75000",
					"USB Cable Braided 3M|120000",
					"Card Reader Multi Format|200000",
					"Surge Protector Power Strip|250000"
				};
				
				for (int i = 0; i < products.length; i++) {
					String[] parts = products[i].split("\\|");
					Product product = new Product();
					product.setId("PRD-" + String.format("%03d", i + 1));
					product.setName(parts[0]);
					product.setPrice(Double.parseDouble(parts[1]));
					productRepository.save(product);
				}
				
				System.out.println("✓ Seeded 25 products for pagination demo");
			}
		};
	}

}
