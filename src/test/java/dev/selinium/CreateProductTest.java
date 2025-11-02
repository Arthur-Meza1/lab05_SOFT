package dev.selinium;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
import java.time.Duration;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CreateProductTest {

    private WebDriver driver;
    private static final String BASE_URL = "http://localhost:8083";
    private static final String CREATE_URL = BASE_URL + "/product/new";

    @BeforeEach
    public void setup() {
        driver = new FirefoxDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    /**
     * CE1 - Caso válido: todos los campos correctamente llenos.
     */
    @Test
    public void testCreateProduct_Valid() {
        driver.get(CREATE_URL);

        driver.findElement(By.name("productId")).sendKeys("101");
        driver.findElement(By.name("description"))
                .sendKeys("Aparece el papucho de Lion Sabroso Kenndy y la suculenta Ada Wong");
        driver.findElement(By.name("price")).sendKeys("11.95");
        driver.findElement(By.name("imageUrl"))
                .sendKeys("https://img1.wallspic.com/previews/6/7/8/0/4/140876/140876-mujer_de_guerrero.jpg");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        assertTrue(Objects.requireNonNull(driver.getCurrentUrl()).contains("/product/"),
                "Debe redirigir a la página del producto creado.");
        assertTrue(Objects.requireNonNull(driver.getPageSource()).contains("Lion Sabroso Kenndy"),
                "Debe mostrar el producto creado correctamente.");
    }

    /**
     * CE2 - Caso inválido: falta la descripción (campo obligatorio).
     */
    @Test
    public void testCreateProduct_MissingDescription() {
        driver.get(CREATE_URL);

        driver.findElement(By.name("productId")).sendKeys("102");
        driver.findElement(By.name("price")).sendKeys("12.50");
        driver.findElement(By.name("imageUrl")).sendKeys("https://example.com/image.jpg");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        assertEquals(CREATE_URL, driver.getCurrentUrl(),
                "Debe permanecer en la página de creación debido al error.");
    }

    /**
     * VL1 - Caso válido: precio mínimo aceptable (0.01)
     */
    @Test
    public void testCreateProduct_MinPrice() {
        driver.get(CREATE_URL);

        driver.findElement(By.name("productId")).sendKeys("103");
        driver.findElement(By.name("description")).sendKeys("Producto con precio mínimo válido");
        driver.findElement(By.name("price")).sendKeys("0.01");
        driver.findElement(By.name("imageUrl")).sendKeys("https://example.com/minprice.jpg");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        assertTrue(Objects.requireNonNull(driver.getCurrentUrl()).contains("/product/"),
                "Debe redirigir correctamente para precio mínimo válido.");
    }

    /**
     * VL2 - Caso inválido: precio negativo.
     */
    @Test
    public void testCreateProduct_NegativePrice() {
        driver.get(CREATE_URL);

        driver.findElement(By.name("productId")).sendKeys("104");
        driver.findElement(By.name("description")).sendKeys("Producto con precio negativo");
        driver.findElement(By.name("price")).sendKeys("-10");
        driver.findElement(By.name("imageUrl")).sendKeys("https://example.com/negativo.jpg");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        assertEquals(CREATE_URL, driver.getCurrentUrl(),
                "Debe quedarse en la página de creación (precio inválido).");
    }

    @AfterEach
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
